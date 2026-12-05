import argparse
import base64
import getpass
import json
import os
import sys
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen


def translate(text, url, username, password):
    credentials = base64.b64encode(f"{username}:{password}".encode()).decode()
    request = Request(url, data=json.dumps({"text": text}).encode(), headers={
        "Authorization": "Basic " + credentials, "Content-Type": "application/json"
    })
    with urlopen(request, timeout=190) as response:
        return json.load(response)["translation"]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Translate a sentence into Moroccan Darija")
    parser.add_argument("text")
    parser.add_argument("--url", default="http://127.0.0.1:8080/api/translate")
    args = parser.parse_args()
    username = os.getenv("TRANSLATOR_USER") or input("Username: ")
    password = os.getenv("TRANSLATOR_PASSWORD") or getpass.getpass()
    try:
        print(translate(args.text, args.url, username, password))
    except (HTTPError, URLError, TimeoutError) as error:
        sys.exit(f"Translation failed: {error}")
