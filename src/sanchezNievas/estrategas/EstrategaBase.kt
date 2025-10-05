package sanchezNievas.estrategas

import sanchezNievas.R2D2Robot
import sanchezNievas.estrategias.Strategy
import kotlin.math.*

abstract class EstrategaBase {
    abstract fun evaluar(robot: R2D2Robot)

    /** ================= Estrategias compartidas ================= */
    protected class Defensive(robot: R2D2Robot) : Strategy(robot) {
        override fun run() {
            robot.ahead((robot.fieldHeight + robot.fieldWidth) / 16.0)
            robot.turnRight(45.0)
            robot.turnGunRight(360.0)
            robot.back((robot.fieldHeight + robot.fieldWidth) / 32.0)
            robot.turnLeft(45.0)
        }

        override fun onScannedRobot() {
            if (robot.scannedDistance < 250) {
                val power = 2.0 * (1 - robot.scannedDistance.toDouble() / 250)
                robot.turnGunTo(robot.scannedAngle)
                robot.fireIfReady(power)
            }
        }

        override fun onHitByBullet() {
            robot.turnRight(90.0 - robot.hitByBulletBearing)
            robot.ahead(100.0)
        }

        override fun onHitWall() {
            robot.alejarDeLaPared()
        }
    }

    protected class AggressiveHunter(robot: R2D2Robot) : Strategy(robot) {
        override fun run() {
            // Movimiento constante para no ser un blanco fácil
            robot.turnAheadRight(100.0, 30.0)
            robot.turnGunRight(30.0) // barrido continuo del cañón
            robot.turnBackLeft(60.0, 20.0)
        }

        override fun onScannedRobot() {
            // --- Potencia del disparo ---
            val power = when {
                robot.scannedDistance > 400 -> 1.5 // lejos → ahorrar energía
                robot.scannedDistance > 200 -> 2.5
                else -> min(3.0, robot.energy / 8.0) // máximo daño sin suicidarse
            }

            // --- Predicción de disparo ---
            val bulletSpeed = 20 - 3 * power
            val time = robot.scannedDistance / bulletSpeed

            // Posición futura estimada del enemigo
            val enemyFutureX = robot.robotX + robot.scannedDistance * cos(Math.toRadians(robot.scannedAngle.toDouble())) +
                    robot.scannedVelocity * time * cos(Math.toRadians(robot.scannedHeading.toDouble()))
            val enemyFutureY = robot.robotY + robot.scannedDistance * sin(Math.toRadians(robot.scannedAngle.toDouble())) +
                    robot.scannedVelocity * time * sin(Math.toRadians(robot.scannedHeading.toDouble()))

            // Ángulo hacia la posición futura
            val dx = enemyFutureX - robot.robotX
            val dy = enemyFutureY - robot.robotY
            val predictedAngle = Math.toDegrees(atan2(dy, dx)).toInt()

            robot.turnGunTo(predictedAngle)
            robot.fireIfReady(power)

            // --- Movimiento ofensivo ---
            if (robot.scannedDistance < 150) {
                robot.turnTo(robot.scannedAngle)
                robot.ahead(robot.scannedDistance / 2)
            }
        }

        override fun onHitByBullet() {
            robot.turnRight(90.0 - robot.hitByBulletBearing)
            robot.ahead(100.0)
        }

        override fun onHitWall() {
            robot.alejarDeLaPared()
        }
    }

    protected class Basica(robot: R2D2Robot) : Strategy(robot) {
        override fun run() {
            robot.ahead(100.0)
            robot.turnGunRight(360.0)
            robot.back(100.0)
            robot.turnGunRight(360.0)
        }

        override fun onScannedRobot() {
            robot.turnGunTo(robot.scannedAngle)
            robot.fireIfReady(1.0)
        }

        override fun onHitByBullet() {
            robot.turnLeft(90.0)
            robot.ahead(100.0)
        }

        override fun onHitWall() {
            robot.alejarDeLaPared()
        }
    }
}
