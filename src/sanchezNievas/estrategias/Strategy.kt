package sanchezNievas.estrategias

import sanchezNievas.R2D2Robot

abstract class Strategy(protected val robot: R2D2Robot) {
    abstract fun onScannedRobot()
    abstract fun onHitByBullet()
    abstract fun onHitWall()
    abstract fun run()
}
