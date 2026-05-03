import java.time.{LocalDate, LocalDateTime}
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
  
  def viewCapacity(): Unit = {
    val states = Simulator.loadState()
    
    println("Power plant source capacities:")
    
    states.foreach { s =>
      println(s"${s.id} (${s.sourceType}) max capacity: ${Simulator.capacity(s.sourceType)} kWh")
    }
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
    else {
      println("View data:")
      println("1. View all")
      println("2. Sort by output")
      println("3. Sort by timestamp")
      println("4. Sort by source ID")
      println("5. Search by source ID")
      println("6. Search by source type")
      println("7. Search by condition")
      print("> ")

      val result = StdIn.readLine() match {
        case "1" => readings

        case "2" => Sort.byOutput(readings)

        case "3" => Sort.byTimestamp(readings)

        case "4" => Sort.bySource(readings)

        case "5" =>
          print("Enter source ID (SL01, WT01, HP01): ")
          val id = StdIn.readLine()
          Search.bySourceId(readings, id)

        case "6" =>
          print("Enter source type (Solar, Wind, Hydro): ")
          StdIn.readLine() match {
            case "Solar" => Search.bySourceType(readings, SourceType.Solar)
            case "Wind" => Search.bySourceType(readings, SourceType.Wind)
            case "Hydro" => Search.bySourceType(readings, SourceType.Hydro)
            case _ =>
              println("Invalid source type. Check out the examples.")
              List.empty
          }

        case "7" =>
          print("Enter condition (Operational/Degraded/Broken): ")
          parseCondition(StdIn.readLine()) match {
            case Some(condition) => Search.byCondition(readings, condition)
            case None =>
              println("Invalid condition.")
              List.empty
          }

        case _ =>
          println("Invalid input.")
          List.empty
      }

      if result.isEmpty then
        println("No matching readings found.")
      else
        result.foreach(println)
    }
  }

  def analyzeData(): Unit = {
    val readings = IO.load()

    println("Analyze:")
    println("1. All data")
    println("2. Hourly")
    println("3. Daily")
    println("4. Weekly")
    println("5. Monthly")
    print("> ")

    val selected = StdIn.readLine() match {
      case "1" => readings
      case "2" =>
        print("Enter date-time, e.g. 2026-01-30T14:00: ")
        Try(LocalDateTime.parse(StdIn.readLine())).toOption
          .map(dt => Filter.hourly(readings, dt))
          .getOrElse {
            println("Invalid date-time format.")
            List.empty
          }

      case "3" =>
        print("Enter date, e.g. 2026-01-30: ")
        Try(LocalDate.parse(StdIn.readLine())).toOption
          .map(d => Filter.daily(readings, d))
          .getOrElse {
            println("Invalid date format.")
            List.empty
          }

      case "4" =>
        print("Enter week start date e.g. 2026-05-04: ")
        Try(LocalDate.parse(StdIn.readLine())).toOption
          .map(d => Filter.weekly(readings, d))
          .getOrElse {
            println("Invalid date format.")
            List.empty
          }

      case "5" =>
        print("Enter year: ")
        val year = Try(StdIn.readLine().toInt).toOption
        print("Enter month: ")
        val month = Try(StdIn.readLine().toInt).toOption

        (year, month) match {
          case (Some(y), Some(m)) => Filter.monthly(readings, y, m)
          case _ =>
            println("Invalid year or month.")
            List.empty
        }

      case _ =>
        println("Invalid input.")
        List.empty

    }

    if selected.isEmpty then println("No data available for this selection.")
    else {
      println("Mean: " + Analysis.mean(selected))
      println("Median: " + Analysis.median(selected))
      println("Mode: " + Analysis.mode(selected))
      println("Range: " + Analysis.range(selected))
      println("Midrange: " + Analysis.midrange(selected))
    }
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
