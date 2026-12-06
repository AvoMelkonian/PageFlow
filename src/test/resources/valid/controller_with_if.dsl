controller Route reads userRole {
  if (userRole == "admin") go Admin;
  otherwise go Home;
}
