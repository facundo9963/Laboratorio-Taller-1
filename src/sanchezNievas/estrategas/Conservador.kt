package sanchezNievas.estrategas

import sanchezNievas.R2D2Robot

object Conservador : EstrategaBase() {
    override fun evaluar(robot: R2D2Robot) {
        if (robot.energy > 70) {
            robot.setStrategy(AggressiveHunter(robot))
        } else {
            robot.setStrategy(Defensive(robot))
        }
    }
}
