import java.io.{File, PrintWriter}

object Control {

  private val StateFile = "src/main/scala/state.txt"

  def updateControl(states: List[Simulator.SourceState], id: String, newControl: Double): List[Simulator.SourceState] =
    states.map { s =>
      if (s.id == id) s.copy(control = newControl) else s
    }

  def updateCondition(states: List[Simulator.SourceState], id: String, newCondition: Condition): List[Simulator.SourceState] =
    states.map { s =>
      if (s.id == id) s.copy(condition = newCondition) else s
    }

  private def readState(): List[Simulator.SourceState] = Simulator.loadState()

  private def writeState(states: List[Simulator.SourceState]): Unit = {
    val pw = new PrintWriter(new File(StateFile))
    states.foreach { s =>
      pw.println(s"${s.id},${s.sourceType},${s.condition},${s.control}")
    }
    pw.close()
  }

  def setSolarAngle(sourceId: String, angle: Double): Unit = {
    val updated = updateControl(readState(), sourceId, angle)
    writeState(updated)
  }

  def setWindDirection(sourceId: String, direction: Double): Unit = {
    val updated = updateControl(readState(), sourceId, direction)
    writeState(updated)
  }

  def setHydroFlowRate(sourceId: String, rate: Double): Unit = {
    val updated = updateControl(readState(), sourceId, rate)
    writeState(updated)
  }

  def setCondition(sourceId: String, condition: Condition): Unit = {
    val updated = updateCondition(readState(), sourceId, condition)
    writeState(updated)
  }
}
