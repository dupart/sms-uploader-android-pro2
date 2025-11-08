<?php
header('Content-Type: application/json; charset=utf-8');

$DB_HOST = 'localhost';
$DB_NAME = 'your_db';
$DB_USER = 'your_user';
$DB_PASS = 'your_pass';

try {
    $pdo = new PDO("mysql:host=$DB_HOST;dbname=$DB_NAME;charset=utf8mb4", $DB_USER, $DB_PASS, [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION
    ]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(['ok'=>false, 'error'=>'DB connection failed']);
    exit;
}

$sender = isset($_POST['sender']) ? trim($_POST['sender']) : null;
$content = isset($_POST['content']) ? trim($_POST['content']) : null;
$ts = isset($_POST['ts']) ? (int)$_POST['ts'] : null;

if (!$sender || !$content || !$ts) {
    http_response_code(400);
    echo json_encode(['ok'=>false, 'error'=>'Missing parameters']);
    exit;
}

try {
    $stmt = $pdo->prepare("INSERT INTO sms_received (sender, content, received_at, raw_timestamp) VALUES (:sender, :content, :received_at, :raw_ts)");
    $received_at = date('Y-m-d H:i:s', intval($ts/1000));
    $stmt->execute([
        ':sender'=>$sender,
        ':content'=>$content,
        ':received_at'=>$received_at,
        ':raw_ts'=>$ts
    ]);
    echo json_encode(['ok'=>true, 'insert_id'=>$pdo->lastInsertId()]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(['ok'=>false, 'error'=>$e->getMessage()]);
}
