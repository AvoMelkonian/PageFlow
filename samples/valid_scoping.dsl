role student;
page Dashboard {
  var int score = 0;
  body { <p>{score}</p> }
}
controller ExamFlow reads user {
  if (user == "student") go Dashboard;
  otherwise go Dashboard;
}
func calculate(int points): int {
  var int bonus = 1;
  return points + bonus;
}
