<?php
require_once __DIR__ . '/../runtime.php';
$pf_username = $_REQUEST['username'] ?? null;
if (($pf_username == 'student')) {
pageflow_runtime_render_page('Courses');
}
pageflow_runtime_render_page('SignIn');
?>
