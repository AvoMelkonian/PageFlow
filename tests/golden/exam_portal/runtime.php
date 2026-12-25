<?php
if (session_status() !== PHP_SESSION_ACTIVE) session_start();

function pageflow_runtime_escape($value): string {
    return htmlspecialchars((string) $value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function pageflow_runtime_require_role(string $requiredRole, string $signInUrl): void {
    if (session_status() !== PHP_SESSION_ACTIVE) session_start();
    if (!isset($_SESSION['role'])) { header('Location: ' . $signInUrl); exit; }
    if ($_SESSION['role'] !== $requiredRole) { http_response_code(403); echo 'Forbidden'; exit; }
}

function pageflow_runtime_render_page(string $page): void {
    $path = __DIR__ . '/views/' . basename($page) . '.php';
    if (!is_file($path)) { http_response_code(404); exit('Page not found'); }
    require $path;
    exit;
}

function pf_greeting($pf_name) {
    return ('Welcome, ' . $pf_name);
}

?>
