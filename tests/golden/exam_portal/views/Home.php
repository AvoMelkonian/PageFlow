<?php
require_once __DIR__ . '/../runtime.php';
?>
<!doctype html>
<html><head><title>PageFlow Learning</title></head><body>
    <main>
      <h1><?= pageflow_runtime_escape(pf_greeting('student')) ?></h1>
      <p>Choose a course to continue.</p>
      <a href="/courses">Courses</a>
    </main>
  </body></html>
