package BangBros;

import robocode.AdvancedRobot;
import robocode.ScannedRobotEvent;
import robocode.HitByBulletEvent;
import robocode.HitWallEvent;
import robocode.HitRobotEvent;
import java.awt.Color;

public class LittleBoyIsLove extends AdvancedRobot {

    @Override
    public void run() {
        // Definir as cores do robô
        setBodyColor(Color.RED);      // corpo vermelho
        setGunColor(Color.WHITE);        // canhão branco
        setRadarColor(Color.WHITE);     // radar branco
        setBulletColor(Color.BLACK);     // bala preta
        setScanColor(Color.WHITE);       // arco de scanner branco

        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);

        while (true) {
            setTurnRadarRight(360);    // radar gira continuamente
            moverComWallSmoothing();   // movimentação evasiva para evitar paredes
            execute();                 // executa comandos simultaneamente
        }
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent event) {
        double absoluteBearing = getHeading() + event.getBearing();
        double gunTurn = robocode.util.Utils.normalRelativeAngleDegrees(absoluteBearing - getGunHeading());
        setTurnGunRight(gunTurn);

        if (Math.abs(gunTurn) < 10 && getGunHeat() == 0) {
            double firePower = event.getDistance() > 200 ? 1 : 3;
            fire(firePower);
        }
    }

    @Override
    public void onHitByBullet(HitByBulletEvent event) {
        setTurnRight(90 - event.getBearing());
        setAhead(150);
    }

    @Override
    public void onHitWall(HitWallEvent event) {
        setBack(100);
        setTurnRight(90);
    }

    @Override
    public void onHitRobot(HitRobotEvent event) {
        // Reagir à colisão com outro robô para evitar ficar preso
        if (event.getBearing() > -90 && event.getBearing() < 90) {
            // Inimigo na frente, recuar e girar para sair da colisão
            setBack(150);
            setTurnRight(90);
        } else {
            // Inimigo atrás, avançar e girar para sair da colisão
            setAhead(150);
            setTurnLeft(90);
        }
        execute();
    }

    public void moverComWallSmoothing() {
        double margin = 150;       // distância minima para evitar paredes
        double wallStick = 120;    // comprimento do "stick" para projeção da posição

        double x = getX();
        double y = getY();
        double battlefieldWidth = getBattleFieldWidth();
        double battlefieldHeight = getBattleFieldHeight();

        double moveDirection = 1; // 1 para frente, -1 para trás
        double targetAngle = Math.toRadians(getHeading()); // ângulo do robô em radianos

        for (int i = 0; i < 20; i++) {
            double projectedX = x + Math.sin(targetAngle) * wallStick;
            double projectedY = y + Math.cos(targetAngle) * wallStick;

            if (projectedX < margin ||
                projectedX > (battlefieldWidth - margin) ||
                projectedY < margin ||
                projectedY > (battlefieldHeight - margin)) {
                // Ajusta ângulo para afastar da parede suavemente
                targetAngle += moveDirection * 0.1;
            } else {
                break; // ponto projetado está seguro
            }
        }

        double angleDiff = robocode.util.Utils.normalRelativeAngle(targetAngle - Math.toRadians(getHeading()));
        setTurnRightRadians(angleDiff);
        setAhead(100 * moveDirection);
    }
}
