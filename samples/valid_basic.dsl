page Home {
  var int score = 10;
  body { <h1>Exam portal</h1> }
}
controller ExamFlow reads user {
  if (user == "student") go Home;
  otherwise go Home;
}
