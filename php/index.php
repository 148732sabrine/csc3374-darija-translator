<?php
declare(strict_types=1);
function escape(string $value): string {
    return htmlspecialchars($value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}
$text = $_POST['text'] ?? '';
$output = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $token = base64_encode(($_POST['user'] ?? '') . ':' . ($_POST['password'] ?? ''));
    $options = ['http' => ['method' => 'POST', 'timeout' => 190, 'ignore_errors' => true,
        'follow_location' => 0,
        'header' => "Content-Type: application/json\r\nAuthorization: Basic " . $token . "\r\n",
        'content' => json_encode(['text' => $text], JSON_THROW_ON_ERROR)]];
    $body = @file_get_contents(getenv('TRANSLATOR_URL') ?: 'http://127.0.0.1:8080/api/translate',
        false, stream_context_create($options));
    $status = $http_response_header[0] ?? '';
    if (str_contains($status, ' 200 ')) {
        $output = json_decode($body, true, flags: JSON_THROW_ON_ERROR)['translation'];
    } elseif (str_contains($status, ' 401 ')) {
        $output = 'Check your username and password.';
    } else {
        $output = 'Translation failed. ' . $status;
    }
}
?>
<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Darija translator</title>
<style>body{font:18px/1.5 system-ui;color:#193a38;max-width:40rem;margin:2rem auto;padding:0 1rem}label{display:block;margin:1rem 0}input,textarea{display:block;width:100%;font:inherit;box-sizing:border-box}button{background:#185a51;color:white;padding:.6rem 1rem;border:0}output{display:block;white-space:pre-wrap}</style>
</head><body><h1>Translate to Darija</h1><form method="post">
<label>Username<input name="user" required autocomplete="username" value="<?=escape($_POST['user'] ?? '')?>"></label>
<label>Password<input type="password" name="password" required autocomplete="current-password"></label>
<label>Source text<textarea name="text" rows="4" maxlength="2000" required><?=escape($text)?></textarea></label>
<button>Translate</button></form><h2>Darija</h2><output dir="auto"><?=escape($output)?></output></body></html>
