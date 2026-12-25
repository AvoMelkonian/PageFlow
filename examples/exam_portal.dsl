role student;

func greeting(string name): string {
  return "Welcome, " + name;
}

page Home {
  head { title: "PageFlow Learning"; }
  body {
    <main>
      <h1>{greeting("student")}</h1>
      <p>Choose a course to continue.</p>
      <a href="/courses">Courses</a>
    </main>
  }
}

page Courses {
  head { title: "Courses"; }
  body { <h1>Available courses</h1><ul><li>Compiler Design</li><li>Web Development</li></ul> }
  requires role student;
}

page SignIn {
  head { title: "Sign in"; }
  body {
    <form action="/controllers/CourseRouter.php" method="post">
      <input name="username"/>
      <button>Sign in</button>
    </form>
  }
}

controller CourseRouter reads username {
  if (username == "student") go Courses;
  otherwise go SignIn;
}
