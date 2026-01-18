<?php
header("Content-Type: application/json");
include "config.php";

$query = "SELECT * FROM todos ORDER BY id DESC";
$result = mysqli_query($conn, $query);

$data = [];

while ($row = mysqli_fetch_assoc($result)) {
    $data[] = [
        "id" => $row["id"],
        "title" => $row["title"],
        "description" => $row["description"]
    ];
}

echo json_encode([
    "status" => true,
    "data" => $data
]);
