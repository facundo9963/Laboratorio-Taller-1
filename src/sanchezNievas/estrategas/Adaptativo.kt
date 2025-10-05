package sanchezNievas.estrategas

import sanchezNievas.R2D2Robot

object Adaptativo : EstrategaBase() {
    override fun evaluar(robot: R2D2Robot) {
        when {
            robot.energy < 50 -> robot.setStrategy(AggressiveHunter(robot))
            robot.others <= 2 -> robot.setStrategy(AggressiveHunter(robot))
            else -> robot.setStrategy(Basica(robot))
        }
    }
}
