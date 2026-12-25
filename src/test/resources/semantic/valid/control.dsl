role student;
func greeting(string name): string {
  return "Hello " + name;
}
page Home {
  body { <p>{greeting("student")}</p> }
  requires role student;
}
controller Router reads choice {
  if (choice == "home") go Home;
  otherwise go Home;
}
