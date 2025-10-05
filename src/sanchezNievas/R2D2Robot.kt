package sanchezNievas

import sanchezNievas.estrategas.Adaptativo
import sanchezNievas.estrategas.EstrategaBase
import sanchezNievas.estrategias.Strategy
import robocode.JuniorRobot

class R2D2Robot : JuniorRobot() {
    // Estratega activo y estrategia activa
    var estrategia: Strategy? = null
    private lateinit var estratega: EstrategaBase

    override fun run() {
        // Colores del robot
        setColors(blue, gray, gray, white, orange)

        // Inicializamos el estratega (singleton)
        estratega = Adaptativo

        // Primera evaluación: asigna estrategia al robot
        estratega.evaluar(this)

        // Bucle principal: delegamos el comportamiento a la estrategia
        while (true) {
            estrategia?.run()
            estratega.evaluar(this)
        }
    }

    override fun onScannedRobot() {
        estratega.evaluar(this)
        estrategia?.onScannedRobot()
    }

    override fun onHitByBullet() {
        estratega.evaluar(this)
        estrategia?.onHitByBullet()
    }

    override fun onHitWall() {
        estratega.evaluar(this)
        estrategia?.onHitWall()
    }

    // ================= Métodos de ayuda =================
    fun fireIfReady(power: Double) {
        if (gunReady) {
            fire(power)
        }
    }

    fun alejarDeLaPared() {
        turnTo(hitWallAngle + 180)
        ahead((fieldHeight + fieldWidth)/8.0)
    }

    fun setStrategy(nueva: Strategy) {
        this.estrategia = nueva
    }
}
