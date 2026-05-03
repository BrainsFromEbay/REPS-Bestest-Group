/**
 * CT60A9602 Functional programming project
 *
 * Bestest group:
 * Jere Villman
 * Ruslan Berenov
 * Modina Priya
 *
 * AI declaration:
 * Jere used the help of AI (ChatGPT) while testing to write a bunch of println lines. No actual code in the end product
 * is produced by AI.
 */

import scala.io.StdIn

// App entry point
@main def runApp(): Unit = {
  val simThread = new Thread(() => Simulator.run())
  simThread.setDaemon(true)
  simThread.start() // start simulator, produces reading each second
  IO.start()

  println("App running.\n")
  menuLoop()
}

def menuLoop(): Unit = {
  println("1. Control source")
  println("2. View data")
  println("3. Analyze data")
  println("4. Show alerts")
  println("5. Start recording")
  println("6. Stop recording")
  println("7. View capacity")
  println("0. Quit")
  print("> ")
  val choice = StdIn.readLine()

  choice match {
    case "1" =>
      Menu.controlMenu()
      menuLoop()
    case "2" =>
      Menu.viewData()
      menuLoop()
    case "3" =>
      Menu.analyzeData()
      menuLoop()
    case "4" =>
      Menu.showAlerts()
      menuLoop()
    case "5" =>
      IO.startRecording()
      println("Recording started.")
      menuLoop()
    case "6" =>
      IO.stopRecording()
      println("Recording stopped.")
      menuLoop()
    case "7" =>
      Menu.viewCapacity()
      menuLoop()
    case "0" => println("Exit.") // exits
    case _   => println("Unknown command"); menuLoop()
  }
}
