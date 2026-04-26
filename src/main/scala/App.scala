import scala.io.StdIn

// App entry point
@main def runApp(): Unit = {
  val simThread = new Thread(() => Simulator.run())
  simThread.setDaemon(true)
  simThread.start() // start simulator, produces reading each second

  println("App running.\n")
  menuLoop()
}

def menuLoop(): Unit = {
  println("1. Control source")
  println("2. View data")
  println("3. Analyze data")
  println("4. Show alerts")
  println("5. Quit")
  print("> ")
  val choice = StdIn.readLine()

  choice match {
    case "1" => Menu.controlMenu(); menuLoop()
    case "2" => println("[IO]"); menuLoop() // put entry point to your section before ";"
    case "3" => println("[Analysis]"); menuLoop() // put entry point to your section before ";"
    case "4" => println("[Alerts]"); menuLoop()
    case "5" => println("Exit.") // exits
    case _   => println("Unknown command"); menuLoop()
  }
}
