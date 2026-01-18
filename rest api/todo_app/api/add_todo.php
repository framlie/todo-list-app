<?php
header("Content-Type: application/json");
include "config.php";

if ($_SERVER["REQUEST_METHOD"] == "POST") {

    $title = $_POST["title"] ?? "";
    $description = $_POST["description"] ?? "";

    if ($title == "") {
        echo json_encode([
            "status" => false,
            "message" => "Judul tidak boleh kosong"
        ]);
        exit;
    }

    $query = "INSERT INTO todos (title, description) VALUES (?, ?)";
    $stmt = mysqli_prepare($conn, $query);
    mysqli_stmt_bind_param($stmt, "ss", $title, $description);
    mysqli_stmt_execute($stmt);

    echo json_encode([
        "status" => true,
        "message" => "To-do berhasil ditambahkan"
    ]);
}
