import scala.io.StdIn
// auxillary menus here

object Menu {

  def parseCondition(s: String): Option[Condition] = s match {
    case "Operational" => Some(Condition.Operational)
    case "Degraded"    => Some(Condition.Degraded)
    case "Broken"      => Some(Condition.Broken)
    case _             => None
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
      case "1" =>
        print("Source ID: "); val id = StdIn.readLine()
        print("Angle (0.0 - 1.0): "); val v = StdIn.readLine().toDouble
        Control.setSolarAngle(id, v)
        println(s"Set $id angle to $v")
      case "2" =>
        print("Source ID: "); val id = StdIn.readLine()
        print("Direction (0.0 - 1.0): "); val v = StdIn.readLine().toDouble
        Control.setWindDirection(id, v)
        println(s"Set $id direction to $v")
      case "3" =>
        print("Source ID: "); val id = StdIn.readLine()
        print("Flow rate (0.0 - 1.0): "); val v = StdIn.readLine().toDouble
        Control.setHydroFlowRate(id, v)
        println(s"Set $id flow rate to $v")
      case "4" =>
        print("Source ID: "); val id = StdIn.readLine()
        print("Condition (Operational/Degraded/Broken): ")
        parseCondition(StdIn.readLine()) match {
          case Some(c) =>
            Control.setCondition(id, c)
            println(s"Set $id condition to $c")
          case None =>
            println("Invalid condition.")
        }
      case "5" => // back
      case _   => println("Unknown option.")
    }
  }
}
