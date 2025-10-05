package sanchezNievas.estrategas

import sanchezNievas.R2D2Robot
import sanchezNievas.estrategias.Strategy
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

abstract class EstrategaBase {
    abstract fun evaluar(robot: R2D2Robot)

    /** ================= Estrategias compartidas ================= */
    protected class Defensive(robot: R2D2Robot) : Strategy(robot) {
        override fun run() {
            robot.ahead((robot.fieldHeight + robot.fieldWidth) / 16)
            robot.turnRight(45)
            robot.turnGunRight(360)
            robot.back((robot.fieldHeight + robot.fieldWidth) / 32)
            robot.turnLeft(45)
        }

        override fun onScannedRobot() {
            if (robot.scannedDistance < 250) {
                val power = 2.0 * (1 - robot.scannedDistance.toDouble() / 250)
                robot.turnGunTo(robot.scannedAngle)
                robot.fireIfReady(power)
            } else {
                robot.turnTo(robot.scannedAngle + 90)
                robot.ahead((robot.fieldHeight + robot.fieldWidth) / 64)
            }
        }

        override fun onHitByBullet() {
            robot.turnRight(robot.hitByBulletBearing + 135);
            robot.ahead((robot.fieldHeight + robot.fieldWidth)/32);
        }

        override fun onHitWall() {
            robot.alejarDeLaPared()
        }
    }

    protected class AggressiveHunter(robot: R2D2Robot) : Strategy(robot) {
        override fun run() {
            robot.turnAheadRight(100, 30)
            robot.turnGunRight(30)
            robot.turnBackLeft(60, 20)
        }

        override fun onScannedRobot() {
            val power: Double
            if (robot.scannedDistance > 400) {
                power = 1.5 // lejos → ahorrar energía
            } else if (robot.scannedDistance > 200) {
                power = 2.5
            } else {
                power = min(3.0, (robot.energy / 8).toDouble()) // máximo daño sin suicidarse
            }

            val bulletSpeed = 20 - 3 * power
            val time = robot.scannedDistance / bulletSpeed

            val enemyFutureX =
                (robot.robotX + robot.scannedDistance * cos(Math.toRadians(robot.scannedAngle.toDouble())) + robot.scannedVelocity * time * cos(
                    Math.toRadians(robot.scannedHeading.toDouble())
                ))
            val enemyFutureY =
                (robot.robotY + robot.scannedDistance * sin(Math.toRadians(robot.scannedAngle.toDouble())) + robot.scannedVelocity * time * sin(
                    Math.toRadians(robot.scannedHeading.toDouble())
                ))

            val dx = enemyFutureX - robot.robotX
            val dy = enemyFutureY - robot.robotY
            val predictedAngle = Math.toDegrees(atan2(dy, dx)).toInt()

            robot.turnGunTo(predictedAngle)
            robot.fireIfReady(power)

            if (robot.scannedDistance < 150) {
                robot.turnAheadRight(120, 40)
            } else if (robot.scannedDistance < 300) {
                robot.turnAheadLeft(150, 25)
            } else {
                robot.turnTo(robot.scannedAngle)
                robot.ahead(180)
            }

            if (robot.scannedEnergy < 20) {
                robot.turnTo(robot.scannedAngle)
                robot.ahead(200)
            }
        }

        override fun onHitByBullet() {
            robot.turnBackRight(120, 60);
            robot.turnGunRight(360);
        }

        override fun onHitWall() {
            robot.alejarDeLaPared()
        }
    }

    protected class Basica(robot: R2D2Robot) : Strategy(robot) {
        override fun run() {
            robot.ahead((robot.fieldHeight + robot.fieldWidth)/8);
            robot.turnRight(45);
            robot.turnGunRight(360);
        }

        override fun onScannedRobot() {
            if (robot.scannedDistance < 400) {
                val power = 3.0 * (1 - robot.scannedDistance.toDouble() / 400)
                robot.turnGunTo(robot.scannedAngle)
                robot.fireIfReady(power)
            }
        }

        override fun onHitByBullet() {
            robot.turnRight(robot.hitByBulletBearing + 90);
            robot.ahead((robot.fieldHeight + robot.fieldWidth)/32);
            robot.turnGunTo(robot.hitByBulletAngle);
        }

        override fun onHitWall() {
            robot.alejarDeLaPared()
        }
    }
}
