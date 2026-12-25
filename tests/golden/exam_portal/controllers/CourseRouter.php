<?php
require_once __DIR__ . '/../runtime.php';
$pf_username = $_REQUEST['username'] ?? null;
if (in_array($pf_username, ['student'], true)) $_SESSION['role'] = $pf_username;
if (!in_array($pf_username, ['student'], true)) unset($_SESSION['role']);
if (($pf_username == 'student')) {
pageflow_runtime_render_page('Courses');
}
pageflow_runtime_render_page('SignIn');
?>
