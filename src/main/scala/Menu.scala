import scala.io.StdIn
import scala.util.Try
// auxiliary menus here

object Menu {

  def parseCondition(s: String): Option[Condition] = s match {
    case "Operational" => Some(Condition.Operational)
    case "Degraded"    => Some(Condition.Degraded)
    case "Broken"      => Some(Condition.Broken)
    case _             => None
  }

  // Returns the source ID if it exists, otherwise None
  def validateId(id: String): Option[String] = {
    val ids = Simulator.loadState().map(_.id)
    if (ids.contains(id)) Some(id) else None
  }

  // Tries to parse a Double in [0.0, 1.0]; None if not a number or out of range
  def parseRatio(s: String): Option[Double] =
    Try(s.toDouble).toOption.filter(v => v >= 0.0 && v <= 1.0)

  def viewData(): Unit = {
    val readings = IO.load()

    if (readings.isEmpty)
      println("No readings found.")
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

  private def runControl(label: String, action: (String, Double) => Unit): Unit = {
    print("Source ID: ")
    val id = StdIn.readLine()
    validateId(id) match {
      case None =>
        println(s"No source with ID '$id'.")
      case Some(validId) =>
        print(s"$label (0.0 - 1.0): ")
        parseRatio(StdIn.readLine()) match {
          case None =>
            println("Invalid number — must be between 0.0 and 1.0.")
          case Some(v) =>
            action(validId, v)
            println(s"Set $validId $label to $v")
        }
    }
  }

  def controlMenu(): Unit = {
    println("1. Set solar angle")
    println("2. Set wind direction")
    println("3. Set hydro flow rate")
    println("4. Set condition")
    println("5. Back")
    print("> ")
    val choice = StdIn.readLine()

    choice match {
      case "1" => runControl("angle", Control.setSolarAngle)
      case "2" => runControl("direction", Control.setWindDirection)
      case "3" => runControl("flow rate", Control.setHydroFlowRate)
      case "4" =>
        print("Source ID: ")
        val id = StdIn.readLine()
        validateId(id) match {
          case None =>
            println(s"No source with ID '$id'.")
          case Some(validId) =>
            print("Condition (Operational/Degraded/Broken): ")
            parseCondition(StdIn.readLine()) match {
              case Some(c) =>
                Control.setCondition(validId, c)
                println(s"Set $validId condition to $c")
              case None =>
                println("Invalid condition.")
            }
        }
      case "5" => // back
      case _   => println("Unknown option.")
    }
  }
}
