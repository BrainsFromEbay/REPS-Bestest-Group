import java.time.{LocalDate, LocalDateTime}

object Filter {

  def hourly(readings: List[Reading], hour: LocalDateTime): List[Reading] = 
    readings.filter(r =>
      r.timestamp.getYear == hour.getYear &&
        r.timestamp.getDayOfYear == hour.getDayOfYear &&
        r.timestamp.getHour == hour.getHour
    )
    
  def daily(readings: List[Reading], date: LocalDate): List[Reading] =
    readings.filter(_.timestamp.toLocalDate == date)
    
  def weekly(readings: List[Reading], weekStart: LocalDate): List[Reading] =
    readings.filter { r =>
      val d = r.timestamp.toLocalDate
      !d.isBefore(weekStart) && d.isBefore(weekStart.plusWeeks(1))
    }
    
  def monthly(readings: List[Reading], year: Int, month: Int): List[Reading] =
    readings.filter(r =>
      r.timestamp.getYear == year && r.timestamp.getMonthValue == month
    )

}
