import scala.io.StdIn

// App entry point
@main def runApp(): Unit = {
  val simThread = new Thread(() => Simulator.run())
  simThread.setDaemon(true)
  simThread.start() // start simulator, produces reading each second

  println("App running.\n")
  menuLoop()
}

def viewData(): Unit = {
  val readings = IO.load()

  if (readings.isEmpty)
    println("No readings fround.")
  else
    readings.foreach(println)
}

def analyzeData(): Unit = {
  val readings = IO.load()

  println("Mean: " + Analysis.mean(readings))
  println("Median: " + Analysis.median(readings))
  println("Mode: " + Analysis.mode(readings))
  println("Range: " + Analysis.range(readings))
  println("Midrange: " + Analysis.midrange(readings))
}

def showAlerts(): Unit = {
  val readings = IO.load()
  val alerts = Alerts.checkAlerts(readings)

  if (alerts.isEmpty)
    println("No alerts.")
  else
    alerts.foreach(println)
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
    case "1" =>
      Menu.controlMenu()
      menuLoop()
    case "2" =>
      viewData()
      menuLoop()
    case "3" =>
      analyzeData()
      menuLoop()
    case "4" =>
      showAlerts()
      menuLoop()
    case "5" => println("Exit.") // exits
    case _   => println("Unknown command"); menuLoop()
  }
}
