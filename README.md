# Darija translator

A Java REST service translates source text into Moroccan Darija. The Chrome side panel, Python command-line client, PHP form, and React Native app all send the same JSON request. The local language model generates the reply.

## Start the model

Install [llama.cpp](https://github.com/ggml-org/llama.cpp/releases) and download [Atlas-Chat-2B.Q5_K_M.gguf](https://huggingface.co/QuantFactory/Atlas-Chat-2B-GGUF). From the folder containing the model, run:

```text
llama-server -m Atlas-Chat-2B.Q5_K_M.gguf --alias local --host 127.0.0.1 --port 8081 -c 4096
```

The model is a separate download. Wait for the model server to report that it is listening. The Java service uses its local chat-completions endpoint. Set `LLM_URL` or `LLM_MODEL` to select another endpoint or model alias.

## Start the Java service

Use JDK 21 or later and Maven. In PowerShell, run the following from the repository root. Enter your own local demo credentials at the prompts.

```powershell
mvn -f service/pom.xml clean package
$env:TRANSLATOR_USER = Read-Host 'Demo username'
$env:TRANSLATOR_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Demo password' -AsSecureString)).Password
java -jar service/target/darija-translator.jar
```

Tomcat listens on `127.0.0.1:8080`. Jersey maps `POST /api/translate` to `TranslatorResource.translate()`. The Jakarta Authentication module reads Basic credentials and asks Tomcat to validate them. Only the configured user has the required role. Use HTTPS when deploying beyond loopback because Basic authentication sends a reusable credential. The local model endpoint should remain bound to loopback.

## Test the endpoint

Save the following as `request.json` in UTF-8, then run the curl command. Curl will prompt for the password when given just the username.

```json
{"text":"Where is the train station?"}
```

```powershell
curl.exe -i -u demo -H "Content-Type: application/json" --data-binary "@request.json" http://127.0.0.1:8080/api/translate
```

Replace `demo` with your username. A successful response contains a `translation` string. Missing or wrong credentials return 401, blank text or more than 2,000 characters returns 400, and an unavailable model returns 502. Model wording can vary.

## Run a client

| Client | How to use it |
| --- | --- |
| Chrome extension | In Chrome 116+, open the extensions manager, enable developer mode, choose **Load unpacked**, and select the `extension` folder. Select text on a page, right-click, and choose **Translate selection to Darija**. The side panel opens with the selection already filled in. Enter your service credentials and press **Translate**. The toolbar icon also opens the panel. |
| Python | Run `python python/translate.py "Where is the market?"`. The standard-library client prompts for credentials or reads the same environment variables as the server. Override the endpoint with `--url`. |
| PHP | Run `php -S 127.0.0.1:8082 -t php` and open the local page on port 8082. Enter your credentials and text. PHP sends the request to Java and displays the escaped translation. Set `TRANSLATOR_URL` to override the service address. |
| React Native | In `mobile`, use Node 22 LTS, run `npm ci`, then `npm start`. Open with an Expo SDK 54-compatible client. The Android emulator uses `10.0.2.2` to reach the host, and the iOS simulator uses `127.0.0.1`. The form also accepts a different service URL, such as an HTTPS deployment for a physical phone. |

## Project structure

- `service` contains the embedded server, authentication module, REST resource and LLM adapter.
- `extension`, `python`, `php`, and `mobile` contain the client projects.
- `architecture` contains the class and deployment diagrams as SVG files and editable PlantUML sources.

The service keeps the HTTP contract independent of the model. Clients only need the translation endpoint, their credentials, and a source sentence. They never contact the model server directly.
