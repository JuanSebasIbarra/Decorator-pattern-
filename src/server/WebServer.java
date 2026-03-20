package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import controller.TowerController;
import model.Tower;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Servidor web simple para gestionar el sistema de torres defensivas.
 * Proporciona endpoints para crear torres y añadir mejoras.
 */
public class WebServer {
    private static final int PORT = 8080;
    private static Tower currentTower;

    public static void main(String[] args) throws IOException {
        currentTower = TowerController.createBasicTower();

        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);

        // Endpoint para servir la página principal
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                serveIndex(exchange);
            }
        });


        server.createContext("/api/stats", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                getStats(exchange);
            }
        });

        // Endpoint para añadir una mejora
        server.createContext("/api/upgrade", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                addUpgrade(exchange);
            }
        });


        server.createContext("/api/reset", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                resetTower(exchange);
            }
        });

        // Endpoint para simular combate
        server.createContext("/api/simulate", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                simulateCombat(exchange);
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("🚀 Servidor iniciado en http://localhost:" + PORT);
        System.out.println("Accede a http://localhost:" + PORT + " en tu navegador");
    }

    private static void serveIndex(HttpExchange exchange) throws IOException {
        String html = loadIndex();
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, html.getBytes(StandardCharsets.UTF_8).length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(html.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void getStats(HttpExchange exchange) throws IOException {
        String response = "{" +
                "\"description\":\"" + escape(currentTower.getDescription()) + "\"," +
                "\"damage\":" + currentTower.getDamage() + "," +
                "\"range\":" + currentTower.getRange() + "," +
                "\"attackSpeed\":" + currentTower.getAttackSpeed() + "," +
                "\"cost\":" + currentTower.getCost() +
                "}";

        sendJsonResponse(exchange, response);
    }

    private static void addUpgrade(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String upgradeType = "basic";

        if (query != null && query.startsWith("type=")) {
            upgradeType = query.substring(5);
        }

        currentTower = TowerController.addUpgrade(currentTower, upgradeType);

        String response = "{" +
                "\"success\":true," +
                "\"message\":\"Mejora añadida: " + upgradeType + "\"," +
                "\"description\":\"" + escape(currentTower.getDescription()) + "\"," +
                "\"cost\":" + currentTower.getCost() +
                "}";

        sendJsonResponse(exchange, response);
    }

    private static void resetTower(HttpExchange exchange) throws IOException {
        currentTower = TowerController.createBasicTower();

        String response = "{" +
                "\"success\":true," +
                "\"message\":\"Torre reiniciada\"," +
                "\"description\":\"" + escape(currentTower.getDescription()) + "\"" +
                "}";

        sendJsonResponse(exchange, response);
    }

    private static void simulateCombat(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        int attacks = 3;

        if (query != null && query.startsWith("attacks=")) {
            try {
                attacks = Integer.parseInt(query.substring(8));
            } catch (NumberFormatException e) {
                attacks = 3;
            }
        }

        StringBuilder simulation = new StringBuilder();
        int totalDamage = 0;

        for (int i = 1; i <= attacks; i++) {
            totalDamage += currentTower.getDamage();
            simulation.append("Ataque ").append(i).append(": +")
                    .append(currentTower.getDamage()).append(" daño (Total: ")
                    .append(totalDamage).append(")\\n");
        }

        String response = "{" +
                "\"totalDamage\":" + totalDamage + "," +
                "\"attacks\":" + attacks + "," +
                "\"perAttack\":" + currentTower.getDamage() + "," +
                "\"simulation\":\"" + escape(simulation.toString()) + "\"" +
                "}";

        sendJsonResponse(exchange, response);
    }

    private static void sendJsonResponse(HttpExchange exchange, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String escape(String str) {
        return str.replace("\"", "\\\"").replace("\n", "\\n");
    }

    private static String loadIndex() {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"es\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>🛡️ TOWER DEFENSE - Patrón Decorator</title>\n" +
                "    <style>\n" +
                "        * {\n" +
                "            margin: 0;\n" +
                "            padding: 0;\n" +
                "            box-sizing: border-box;\n" +
                "            user-select: none;\n" +
                "        }\n" +
                "        \n" +
                "        body {\n" +
                "            font-family: 'Arial Black', Arial, sans-serif;\n" +
                "            background: radial-gradient(ellipse at center, #0f0f23 0%, #1a1a2e 50%, #16213e 100%);\n" +
                "            min-height: 100vh;\n" +
                "            overflow: hidden;\n" +
                "            cursor: default;\n" +
                "        }\n" +
                "        \n" +
                "        /* Estrellas de fondo */\n" +
                "        .stars {\n" +
                "            position: fixed;\n" +
                "            top: 0;\n" +
                "            left: 0;\n" +
                "            width: 100%;\n" +
                "            height: 100%;\n" +
                "            pointer-events: none;\n" +
                "            z-index: 1;\n" +
                "        }\n" +
                "        \n" +
                "        .star {\n" +
                "            position: absolute;\n" +
                "            background: white;\n" +
                "            border-radius: 50%;\n" +
                "            animation: twinkle 2s infinite;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes twinkle {\n" +
                "            0%, 100% { opacity: 0.3; transform: scale(1); }\n" +
                "            50% { opacity: 1; transform: scale(1.5); }\n" +
                "        }\n" +
                "        \n" +
                "        .game-container {\n" +
                "            position: relative;\n" +
                "            width: 100vw;\n" +
                "            height: 100vh;\n" +
                "            display: flex;\n" +
                "            flex-direction: column;\n" +
                "            z-index: 10;\n" +
                "        }\n" +
                "        \n" +
                "        /* HEADER DEL JUEGO */\n" +
                "        .game-header {\n" +
                "            height: 80px;\n" +
                "            background: linear-gradient(135deg, rgba(26, 26, 46, 0.9) 0%, rgba(22, 33, 62, 0.9) 100%);\n" +
                "            border-bottom: 3px solid #4a5568;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: space-between;\n" +
                "            padding: 0 30px;\n" +
                "            box-shadow: 0 0 20px rgba(74, 85, 104, 0.5);\n" +
                "        }\n" +
                "        \n" +
                "        .game-title {\n" +
                "            font-size: 28px;\n" +
                "            font-weight: bold;\n" +
                "            color: #63b3ed;\n" +
                "            text-shadow: 0 0 10px rgba(99, 179, 237, 0.8);\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 15px;\n" +
                "        }\n" +
                "        \n" +
                "        .game-title::before {\n" +
                "            content: '🛡️';\n" +
                "            font-size: 35px;\n" +
                "            animation: shieldGlow 2s infinite;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes shieldGlow {\n" +
                "            0%, 100% { filter: drop-shadow(0 0 5px #63b3ed); }\n" +
                "            50% { filter: drop-shadow(0 0 15px #63b3ed); }\n" +
                "        }\n" +
                "        \n" +
                "        .stats-bar {\n" +
                "            display: flex;\n" +
                "            gap: 30px;\n" +
                "            align-items: center;\n" +
                "        }\n" +
                "        \n" +
                "        .stat-item {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 8px;\n" +
                "            background: rgba(255, 255, 255, 0.1);\n" +
                "            padding: 8px 15px;\n" +
                "            border-radius: 20px;\n" +
                "            border: 1px solid rgba(255, 255, 255, 0.2);\n" +
                "            font-size: 14px;\n" +
                "            color: white;\n" +
                "            font-weight: bold;\n" +
                "        }\n" +
                "        \n" +
                "        .stat-value {\n" +
                "            color: #ffd700;\n" +
                "            font-size: 16px;\n" +
                "        }\n" +
                "        \n" +
                "        /* MAPA DE JUEGO */\n" +
                "        .game-map {\n" +
                "            flex: 1;\n" +
                "            position: relative;\n" +
                "            background: \n" +
                "                radial-gradient(circle at 20% 20%, rgba(74, 85, 104, 0.3) 0%, transparent 50%),\n" +
                "                radial-gradient(circle at 80% 80%, rgba(99, 179, 237, 0.2) 0%, transparent 50%),\n" +
                "                linear-gradient(135deg, #2d3748 0%, #1a202c 100%);\n" +
                "            border: 2px solid #4a5568;\n" +
                "            overflow: hidden;\n" +
                "            margin: 10px;\n" +
                "            border-radius: 15px;\n" +
                "            box-shadow: inset 0 0 50px rgba(0, 0, 0, 0.5);\n" +
                "        }\n" +
                "        \n" +
                "        /* TORRE PRINCIPAL */\n" +
                "        .main-tower {\n" +
                "            position: absolute;\n" +
                "            bottom: 50px;\n" +
                "            left: 50%;\n" +
                "            transform: translateX(-50%);\n" +
                "            width: 150px;\n" +
                "            height: 150px;\n" +
                "            z-index: 20;\n" +
                "        }\n" +
                "        \n" +
                "        .tower {\n" +
                "            width: 100%;\n" +
                "            height: 100%;\n" +
                "            position: relative;\n" +
                "            transition: all 0.3s ease;\n" +
                "            cursor: pointer;\n" +
                "        }\n" +
                "        \n" +
                "        .tower:hover {\n" +
                "            transform: scale(1.05);\n" +
                "        }\n" +
                "        \n" +
                "        .tower-base {\n" +
                "            position: absolute;\n" +
                "            bottom: 0;\n" +
                "            left: 50%;\n" +
                "            transform: translateX(-50%);\n" +
                "            width: 80px;\n" +
                "            height: 60px;\n" +
                "            background: linear-gradient(135deg, #718096 0%, #4a5568 100%);\n" +
                "            border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%;\n" +
                "            border: 4px solid #2d3748;\n" +
                "            box-shadow: 0 0 30px rgba(113, 128, 150, 0.4);\n" +
                "        }\n" +
                "        \n" +
                "        .tower-middle {\n" +
                "            position: absolute;\n" +
                "            bottom: 40px;\n" +
                "            left: 50%;\n" +
                "            transform: translateX(-50%);\n" +
                "            width: 60px;\n" +
                "            height: 50px;\n" +
                "            background: linear-gradient(135deg, #a0aec0 0%, #718096 100%);\n" +
                "            border-radius: 50%;\n" +
                "            border: 3px solid #4a5568;\n" +
                "        }\n" +
                "        \n" +
                "        .tower-top {\n" +
                "            position: absolute;\n" +
                "            top: 20px;\n" +
                "            left: 50%;\n" +
                "            transform: translateX(-50%);\n" +
                "            width: 50px;\n" +
                "            height: 50px;\n" +
                "            background: linear-gradient(135deg, #e2e8f0 0%, #cbd5e0 100%);\n" +
                "            border-radius: 50%;\n" +
                "            border: 3px solid #4a5568;\n" +
                "            transition: all 0.3s ease;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: center;\n" +
                "            font-size: 24px;\n" +
                "        }\n" +
                "        \n" +
                "        .tower-barrel {\n" +
                "            position: absolute;\n" +
                "            top: 35px;\n" +
                "            left: 50%;\n" +
                "            transform: translateX(-50%);\n" +
                "            width: 35px;\n" +
                "            height: 12px;\n" +
                "            background: linear-gradient(90deg, #2d3748 0%, #4a5568 100%);\n" +
                "            border-radius: 6px;\n" +
                "            transition: all 0.3s ease;\n" +
                "            box-shadow: 0 0 10px rgba(45, 55, 72, 0.5);\n" +
                "        }\n" +
                "        \n" +
                "        /* MEJORAS VISUALES */\n" +
                "        .rapid-fire .tower-top {\n" +
                "            background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);\n" +
                "            box-shadow: 0 0 20px rgba(255, 107, 107, 0.8);\n" +
                "            animation: rapidFireGlow 0.8s infinite alternate;\n" +
                "        }\n" +
                "        \n" +
                "        .rapid-fire .tower-barrel {\n" +
                "            background: linear-gradient(90deg, #ff6b6b 0%, #ee5a24 100%);\n" +
                "            box-shadow: 0 0 15px rgba(255, 107, 107, 0.6);\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes rapidFireGlow {\n" +
                "            0% { box-shadow: 0 0 20px rgba(255, 107, 107, 0.8); }\n" +
                "            100% { box-shadow: 0 0 30px rgba(255, 107, 107, 1.2); }\n" +
                "        }\n" +
                "        \n" +
                "        .freeze .tower-top {\n" +
                "            background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);\n" +
                "            box-shadow: 0 0 20px rgba(78, 205, 196, 0.8);\n" +
                "        }\n" +
                "        \n" +
                "        .freeze .tower-middle {\n" +
                "            background: linear-gradient(135deg, #a0e6ff 0%, #4ecdc4 100%);\n" +
                "        }\n" +
                "        \n" +
                "        .freeze .tower-base {\n" +
                "            background: linear-gradient(135deg, #a0e6ff 0%, #4ecdc4 100%);\n" +
                "            box-shadow: 0 0 25px rgba(78, 205, 196, 0.5);\n" +
                "        }\n" +
                "        \n" +
                "        .shield .tower-base {\n" +
                "            background: linear-gradient(135deg, #ffd93d 0%, #ffb142 100%);\n" +
                "            box-shadow: 0 0 25px rgba(255, 217, 61, 0.7);\n" +
                "            animation: shieldPulse 2s infinite;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes shieldPulse {\n" +
                "            0%, 100% { transform: translateX(-50%) scale(1); }\n" +
                "            50% { transform: translateX(-50%) scale(1.05); }\n" +
                "        }\n" +
                "        \n" +
                "        .gold .tower-top {\n" +
                "            background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);\n" +
                "            box-shadow: 0 0 20px rgba(255, 215, 0, 1);\n" +
                "        }\n" +
                "        \n" +
                "        .gold .tower-middle {\n" +
                "            background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);\n" +
                "        }\n" +
                "        \n" +
                "        /* ENEMIGOS */\n" +
                "        .enemy {\n" +
                "            position: absolute;\n" +
                "            width: 60px;\n" +
                "            height: 60px;\n" +
                "            background: linear-gradient(135deg, #e53e3e 0%, #c53030 100%);\n" +
                "            border-radius: 50%;\n" +
                "            border: 4px solid #742a2a;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: center;\n" +
                "            font-size: 30px;\n" +
                "            color: white;\n" +
                "            font-weight: bold;\n" +
                "            transition: all 0.3s ease;\n" +
                "            cursor: pointer;\n" +
                "            z-index: 15;\n" +
                "            box-shadow: 0 0 15px rgba(229, 62, 62, 0.4);\n" +
                "        }\n" +
                "        \n" +
                "        .enemy:hover {\n" +
                "            transform: scale(1.1);\n" +
                "            box-shadow: 0 0 20px rgba(229, 62, 62, 0.6);\n" +
                "        }\n" +
                "        \n" +
                "        .enemy.hit {\n" +
                "            background: linear-gradient(135deg, #ff6b6b 0%, #e53e3e 100%);\n" +
                "            transform: scale(1.3);\n" +
                "            box-shadow: 0 0 25px rgba(255, 107, 107, 0.9);\n" +
                "            animation: hitShake 0.3s ease-in-out;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes hitShake {\n" +
                "            0%, 100% { transform: scale(1.3) translateX(0); }\n" +
                "            25% { transform: scale(1.3) translateX(-5px); }\n" +
                "            75% { transform: scale(1.3) translateX(5px); }\n" +
                "        }\n" +
                "        \n" +
                "        .enemy.frozen {\n" +
                "            background: linear-gradient(135deg, #4ecdc4 0%, #38b2ac 100%);\n" +
                "            animation: frozenShimmer 2s infinite;\n" +
                "            box-shadow: 0 0 20px rgba(78, 205, 196, 0.8);\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes frozenShimmer {\n" +
                "            0%, 100% { opacity: 1; }\n" +
                "            50% { opacity: 0.8; }\n" +
                "        }\n" +
                "        \n" +
                "        .enemy.dead {\n" +
                "            opacity: 0.3;\n" +
                "            transform: scale(0.8);\n" +
                "            content: '💀';\n" +
                "        }\n" +
                "        \n" +
                "        /* ANIMACIONES DE COMBATE */\n" +
                "        .attacking .tower-barrel {\n" +
                "            animation: attackRecoil 0.2s ease-in-out;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes attackRecoil {\n" +
                "            0% { transform: translateX(-50%) scaleY(1); }\n" +
                "            50% { transform: translateX(-50%) scaleY(1.3); }\n" +
                "            100% { transform: translateX(-50%) scaleY(1); }\n" +
                "        }\n" +
                "        \n" +
                "        .projectile {\n" +
                "            position: absolute;\n" +
                "            width: 12px;\n" +
                "            height: 12px;\n" +
                "            background: linear-gradient(45deg, #ff6b6b, #ee5a24);\n" +
                "            border-radius: 50%;\n" +
                "            box-shadow: 0 0 15px rgba(255, 107, 107, 1);\n" +
                "            animation: projectileFlight 0.8s ease-out forwards;\n" +
                "            pointer-events: none;\n" +
                "            z-index: 25;\n" +
                "        }\n" +
                "        \n" +
                "        .projectile.rapid {\n" +
                "            animation: projectileFlight 0.5s ease-out forwards;\n" +
                "            box-shadow: 0 0 20px rgba(255, 107, 107, 1.5);\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes projectileFlight {\n" +
                "            0% { \n" +
                "                transform: translateX(0) translateY(0) scale(1);\n" +
                "                opacity: 1;\n" +
                "            }\n" +
                "            50% { \n" +
                "                transform: translateX(100px) translateY(-60px) scale(1.2);\n" +
                "                opacity: 1;\n" +
                "            }\n" +
                "            100% { \n" +
                "                transform: translateX(200px) translateY(-120px) scale(0.5);\n" +
                "                opacity: 0;\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        .freeze-effect {\n" +
                "            position: absolute;\n" +
                "            width: 40px;\n" +
                "            height: 40px;\n" +
                "            background: radial-gradient(circle, rgba(78, 205, 196, 0.9) 0%, transparent 80%);\n" +
                "            border-radius: 50%;\n" +
                "            animation: freezeBurst 1s ease-out forwards;\n" +
                "            pointer-events: none;\n" +
                "            z-index: 30;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes freezeBurst {\n" +
                "            0% { transform: scale(0); opacity: 1; }\n" +
                "            50% { transform: scale(2); opacity: 0.8; }\n" +
                "            100% { transform: scale(3); opacity: 0; }\n" +
                "        }\n" +
                "        \n" +
                "        .gold-sparkle {\n" +
                "            position: absolute;\n" +
                "            width: 20px;\n" +
                "            height: 20px;\n" +
                "            background: radial-gradient(circle, rgba(255, 215, 0, 1) 0%, transparent 80%);\n" +
                "            border-radius: 50%;\n" +
                "            animation: goldTwinkle 1.5s ease-in-out infinite;\n" +
                "            pointer-events: none;\n" +
                "            z-index: 5;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes goldTwinkle {\n" +
                "            0%, 100% { transform: scale(0.8); opacity: 0.7; }\n" +
                "            50% { transform: scale(1.5); opacity: 1; }\n" +
                "        }\n" +
                "        \n" +
                "        .damage-text {\n" +
                "            position: absolute;\n" +
                "            color: #ff6b6b;\n" +
                "            font-weight: bold;\n" +
                "            font-size: 20px;\n" +
                "            text-shadow: 0 0 8px rgba(255, 107, 107, 1);\n" +
                "            pointer-events: none;\n" +
                "            z-index: 35;\n" +
                "            animation: damageFloatUp 1.2s ease-out forwards;\n" +
                "        }\n" +
                "        \n" +
                "        @keyframes damageFloatUp {\n" +
                "            0% { \n" +
                "                transform: translateY(0) scale(1);\n" +
                "                opacity: 1;\n" +
                "            }\n" +
                "            100% { \n" +
                "                transform: translateY(-60px) scale(1.2);\n" +
                "                opacity: 0;\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        /* PANEL DE CONTROL */\n" +
                "        .control-panel {\n" +
                "            position: absolute;\n" +
                "            top: 100px;\n" +
                "            right: 20px;\n" +
                "            width: 280px;\n" +
                "            background: linear-gradient(135deg, rgba(26, 26, 46, 0.95) 0%, rgba(22, 33, 62, 0.95) 100%);\n" +
                "            border-radius: 15px;\n" +
                "            border: 2px solid #4a5568;\n" +
                "            box-shadow: 0 0 30px rgba(74, 85, 104, 0.5);\n" +
                "            z-index: 50;\n" +
                "        }\n" +
                "        \n" +
                "        .panel-header {\n" +
                "            padding: 15px;\n" +
                "            border-bottom: 1px solid #4a5568;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        \n" +
                "        .panel-header h3 {\n" +
                "            color: #63b3ed;\n" +
                "            font-size: 18px;\n" +
                "            margin: 0;\n" +
                "            text-shadow: 0 0 5px rgba(99, 179, 237, 0.5);\n" +
                "        }\n" +
                "        \n" +
                "        .panel-content {\n" +
                "            padding: 15px;\n" +
                "        }\n" +
                "        \n" +
                "        .tower-info {\n" +
                "            margin-bottom: 20px;\n" +
                "        }\n" +
                "        \n" +
                "        .tower-description {\n" +
                "            color: #e2e8f0;\n" +
                "            font-size: 12px;\n" +
                "            margin-bottom: 10px;\n" +
                "            padding: 8px;\n" +
                "            background: rgba(99, 179, 237, 0.1);\n" +
                "            border-radius: 5px;\n" +
                "            border-left: 3px solid #63b3ed;\n" +
                "        }\n" +
                "        \n" +
                "        .stats-grid {\n" +
                "            display: grid;\n" +
                "            grid-template-columns: 1fr 1fr;\n" +
                "            gap: 8px;\n" +
                "            margin-bottom: 15px;\n" +
                "        }\n" +
                "        \n" +
                "        .stat-box {\n" +
                "            background: rgba(255, 255, 255, 0.05);\n" +
                "            padding: 8px;\n" +
                "            border-radius: 5px;\n" +
                "            text-align: center;\n" +
                "            border: 1px solid rgba(255, 255, 255, 0.1);\n" +
                "        }\n" +
                "        \n" +
                "        .stat-box .label {\n" +
                "            color: #a0aec0;\n" +
                "            font-size: 10px;\n" +
                "            margin-bottom: 2px;\n" +
                "        }\n" +
                "        \n" +
                "        .stat-box .value {\n" +
                "            color: #ffd700;\n" +
                "            font-size: 14px;\n" +
                "            font-weight: bold;\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-section {\n" +
                "            margin-bottom: 15px;\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-section h4 {\n" +
                "            color: #e2e8f0;\n" +
                "            font-size: 14px;\n" +
                "            margin-bottom: 8px;\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-grid {\n" +
                "            display: grid;\n" +
                "            grid-template-columns: 1fr;\n" +
                "            gap: 6px;\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-btn {\n" +
                "            width: 100%;\n" +
                "            padding: 10px;\n" +
                "            border: none;\n" +
                "            border-radius: 8px;\n" +
                "            font-size: 11px;\n" +
                "            font-weight: bold;\n" +
                "            cursor: pointer;\n" +
                "            transition: all 0.3s ease;\n" +
                "            text-transform: uppercase;\n" +
                "            letter-spacing: 0.5px;\n" +
                "            position: relative;\n" +
                "            overflow: hidden;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-btn:hover {\n" +
                "            transform: translateY(-2px);\n" +
                "            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-btn:active {\n" +
                "            transform: scale(0.98);\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-btn::before {\n" +
                "            content: '';\n" +
                "            position: absolute;\n" +
                "            top: 0;\n" +
                "            left: -100%;\n" +
                "            width: 100%;\n" +
                "            height: 100%;\n" +
                "            background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);\n" +
                "            transition: left 0.5s;\n" +
                "        }\n" +
                "        \n" +
                "        .upgrade-btn:hover::before {\n" +
                "            left: 100%;\n" +
                "        }\n" +
                "        \n" +
                "        .btn-rapid {\n" +
                "            background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);\n" +
                "            color: white;\n" +
                "            box-shadow: 0 0 10px rgba(255, 107, 107, 0.4);\n" +
                "        }\n" +
                "        \n" +
                "        .btn-freeze {\n" +
                "            background: linear-gradient(135deg, #4ecdc4 0%, #26a69a 100%);\n" +
                "            color: white;\n" +
                "            box-shadow: 0 0 10px rgba(78, 205, 196, 0.4);\n" +
                "        }\n" +
                "        \n" +
                "        .btn-shield {\n" +
                "            background: linear-gradient(135deg, #ffd93d 0%, #ffb142 100%);\n" +
                "            color: #2d3748;\n" +
                "            box-shadow: 0 0 10px rgba(255, 217, 61, 0.4);\n" +
                "        }\n" +
                "        \n" +
                "        .btn-gold {\n" +
                "            background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);\n" +
                "            color: #2d3748;\n" +
                "            box-shadow: 0 0 10px rgba(255, 215, 0, 0.4);\n" +
                "        }\n" +
                "        \n" +
                "        .btn-attack {\n" +
                "            background: linear-gradient(135deg, #e53e3e 0%, #c53030 100%);\n" +
                "            color: white;\n" +
                "            margin-top: 10px;\n" +
                "            box-shadow: 0 0 10px rgba(229, 62, 62, 0.4);\n" +
                "            font-size: 12px;\n" +
                "            padding: 12px;\n" +
                "        }\n" +
                "        \n" +
                "        .btn-reset {\n" +
                "            background: linear-gradient(135deg, #718096 0%, #4a5568 100%);\n" +
                "            color: white;\n" +
                "            margin-top: 8px;\n" +
                "        }\n" +
                "        \n" +
                "        .combat-log {\n" +
                "            margin-top: 15px;\n" +
                "            padding: 10px;\n" +
                "            background: rgba(0, 0, 0, 0.4);\n" +
                "            border-radius: 5px;\n" +
                "            max-height: 120px;\n" +
                "            overflow-y: auto;\n" +
                "            font-family: 'Courier New', monospace;\n" +
                "            font-size: 9px;\n" +
                "            color: #a0aec0;\n" +
                "            display: none;\n" +
                "        }\n" +
                "        \n" +
                "        .combat-log.active {\n" +
                "            display: block;\n" +
                "        }\n" +
                "        \n" +
                "        .combat-entry {\n" +
                "            margin-bottom: 3px;\n" +
                "            padding: 2px 4px;\n" +
                "            background: rgba(255, 255, 255, 0.05);\n" +
                "            border-radius: 3px;\n" +
                "        }\n" +
                "        \n" +
                "        /* RESPONSIVE */\n" +
                "        @media (max-width: 768px) {\n" +
                "            .control-panel {\n" +
                "                position: static;\n" +
                "                width: 100%;\n" +
                "                margin: 10px;\n" +
                "            }\n" +
                "            \n" +
                "            .game-header {\n" +
                "                padding: 0 15px;\n" +
                "                height: 60px;\n" +
                "            }\n" +
                "            \n" +
                "            .game-title {\n" +
                "                font-size: 20px;\n" +
                "            }\n" +
                "            \n" +
                "            .stats-bar {\n" +
                "                gap: 15px;\n" +
                "            }\n" +
                "            \n" +
                "            .stat-item {\n" +
                "                padding: 6px 10px;\n" +
                "                font-size: 12px;\n" +
                "            }\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <!-- Estrellas de fondo -->\n" +
                "    <div class=\"stars\" id=\"stars\"></div>\n" +
                "    \n" +
                "    <div class=\"game-container\">\n" +
                "        <!-- HEADER -->\n" +
                "        <div class=\"game-header\">\n" +
                "            <div class=\"game-title\">\n" +
                "                TOWER DEFENSE\n" +
                "            </div>\n" +
                "            <div class=\"stats-bar\">\n" +
                "                <div class=\"stat-item\">\n" +
                "                    <span>⚔️</span>\n" +
                "                    <span class=\"stat-value\" id=\"damage\">10</span>\n" +
                "                </div>\n" +
                "                <div class=\"stat-item\">\n" +
                "                    <span>⚡</span>\n" +
                "                    <span class=\"stat-value\" id=\"attackSpeed\">1</span>\n" +
                "                </div>\n" +
                "                <div class=\"stat-item\">\n" +
                "                    <span>💰</span>\n" +
                "                    <span class=\"stat-value\" id=\"cost\">100</span>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        \n" +
                "        <!-- MAPA DE JUEGO -->\n" +
                "        <div class=\"game-map\" id=\"gameMap\">\n" +
                "            <!-- Torre principal -->\n" +
                "            <div class=\"main-tower\">\n" +
                "                <div class=\"tower\" id=\"tower\">\n" +
                "                    <div class=\"tower-base\"></div>\n" +
                "                    <div class=\"tower-middle\"></div>\n" +
                "                    <div class=\"tower-top\">🏰</div>\n" +
                "                    <div class=\"tower-barrel\"></div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            \n" +
                "            <!-- Enemigos aparecerán aquí -->\n" +
                "        </div>\n" +
                "        \n" +
                "        <!-- PANEL DE CONTROL -->\n" +
                "        <div class=\"control-panel\">\n" +
                "            <div class=\"panel-header\">\n" +
                "                <h3>Panel de Control</h3>\n" +
                "            </div>\n" +
                "            <div class=\"panel-content\">\n" +
                "                <div class=\"tower-info\">\n" +
                "                    <div class=\"tower-description\" id=\"description\">Torre básica</div>\n" +
                "                    \n" +
                "                    <div class=\"stats-grid\">\n" +
                "                        <div class=\"stat-box\">\n" +
                "                            <div class=\"label\">RANGO</div>\n" +
                "                            <div class=\"value\" id=\"range\">5</div>\n" +
                "                        </div>\n" +
                "                        <div class=\"stat-box\">\n" +
                "                            <div class=\"label\">NIVEL</div>\n" +
                "                            <div class=\"value\" id=\"level\">1</div>\n" +
                "                        </div>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                \n" +
                "                <div class=\"upgrade-section\">\n" +
                "                    <h4>🔧 Mejoras Disponibles</h4>\n" +
                "                    <div class=\"upgrade-grid\">\n" +
                "                        <button class=\"upgrade-btn btn-rapid\" onclick=\"addUpgrade('rapidfire')\">⚡ Disparo Rápido</button>\n" +
                "                        <button class=\"upgrade-btn btn-freeze\" onclick=\"addUpgrade('freeze')\">❄️ Congelación</button>\n" +
                "                        <button class=\"upgrade-btn btn-shield\" onclick=\"addUpgrade('shield')\">🛡️ Escudo</button>\n" +
                "                        <button class=\"upgrade-btn btn-gold\" onclick=\"addUpgrade('gold')\">💰 Generación de Oro</button>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                \n" +
                "                <button class=\"upgrade-btn btn-attack\" onclick=\"attack()\">🔥 ATACAR ENEMIGOS</button>\n" +
                "                <button class=\"upgrade-btn btn-reset\" onclick=\"resetTower()\">🔄 REINICIAR TORRE</button>\n" +
                "                \n" +
                "                <div class=\"combat-log\" id=\"combatLog\"></div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "    \n" +
                "    <script>\n" +
                "        let enemies = [];\n" +
                "        let enemyId = 0;\n" +
                "        let combatLog = [];\n" +
                "        let towerLevel = 1;\n" +
                "        \n" +
                "        // Crear estrellas de fondo\n" +
                "        function createStars() {\n" +
                "            const starsContainer = document.getElementById('stars');\n" +
                "            for (let i = 0; i < 100; i++) {\n" +
                "                const star = document.createElement('div');\n" +
                "                star.className = 'star';\n" +
                "                star.style.left = Math.random() * 100 + '%';\n" +
                "                star.style.top = Math.random() * 100 + '%';\n" +
                "                star.style.width = (Math.random() * 3 + 1) + 'px';\n" +
                "                star.style.height = star.style.width;\n" +
                "                star.style.animationDelay = (Math.random() * 2) + 's';\n" +
                "                starsContainer.appendChild(star);\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        // Cargar estadísticas iniciales\n" +
                "        window.addEventListener('load', function() {\n" +
                "            createStars();\n" +
                "            updateStats();\n" +
                "            spawnEnemies();\n" +
                "        });\n" +
                "        \n" +
                "        async function updateStats() {\n" +
                "            try {\n" +
                "                const response = await fetch('/api/stats');\n" +
                "                const data = await response.json();\n" +
                "                \n" +
                "                document.getElementById('description').textContent = data.description;\n" +
                "                document.getElementById('damage').textContent = data.damage;\n" +
                "                document.getElementById('range').textContent = data.range;\n" +
                "                document.getElementById('attackSpeed').textContent = data.attackSpeed;\n" +
                "                document.getElementById('cost').textContent = data.cost;\n" +
                "                document.getElementById('level').textContent = towerLevel;\n" +
                "                \n" +
                "                // Actualizar apariencia visual de la torre\n" +
                "                updateTowerAppearance(data.description);\n" +
                "            } catch (error) {\n" +
                "                console.error('Error al cargar estadísticas:', error);\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        function updateTowerAppearance(description) {\n" +
                "            const tower = document.getElementById('tower');\n" +
                "            \n" +
                "            // Reset classes\n" +
                "            tower.className = 'tower';\n" +
                "            \n" +
                "            // Add upgrade classes based on description\n" +
                "            if (description.includes('Disparo rápido')) {\n" +
                "                tower.classList.add('rapid-fire');\n" +
                "                towerLevel = Math.max(towerLevel, 2);\n" +
                "            }\n" +
                "            if (description.includes('Congelación')) {\n" +
                "                tower.classList.add('freeze');\n" +
                "                towerLevel = Math.max(towerLevel, 3);\n" +
                "            }\n" +
                "            if (description.includes('Escudo')) {\n" +
                "                tower.classList.add('shield');\n" +
                "                towerLevel = Math.max(towerLevel, 4);\n" +
                "            }\n" +
                "            if (description.includes('Generación de oro')) {\n" +
                "                tower.classList.add('gold');\n" +
                "                towerLevel = Math.max(towerLevel, 5);\n" +
                "                spawnGoldSparkles();\n" +
                "            }\n" +
                "            \n" +
                "            document.getElementById('level').textContent = towerLevel;\n" +
                "        }\n" +
                "        \n" +
                "        function spawnGoldSparkles() {\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            \n" +
                "            // Remove existing sparkles\n" +
                "            document.querySelectorAll('.gold-sparkle').forEach(el => el.remove());\n" +
                "            \n" +
                "            // Add new sparkles around the tower\n" +
                "            for (let i = 0; i < 8; i++) {\n" +
                "                const sparkle = document.createElement('div');\n" +
                "                sparkle.className = 'gold-sparkle';\n" +
                "                sparkle.style.left = (45 + Math.random() * 10) + '%';\n" +
                "                sparkle.style.top = (40 + Math.random() * 20) + '%';\n" +
                "                sparkle.style.animationDelay = (i * 0.2) + 's';\n" +
                "                gameMap.appendChild(sparkle);\n" +
                "                \n" +
                "                setTimeout(() => sparkle.remove(), 4000);\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        async function addUpgrade(upgradeType) {\n" +
                "            try {\n" +
                "                const response = await fetch('/api/upgrade?type=' + upgradeType);\n" +
                "                const data = await response.json();\n" +
                "                \n" +
                "                if (data.success) {\n" +
                "                    updateStats();\n" +
                "                    addCombatLog('✅ Mejora añadida: ' + upgradeType);\n" +
                "                    \n" +
                "                    // Efecto visual de mejora\n" +
                "                    flashUpgradeEffect(upgradeType);\n" +
                "                    \n" +
                "                    // Efecto de sonido (visual)\n" +
                "                    createUpgradeParticles(upgradeType);\n" +
                "                }\n" +
                "            } catch (error) {\n" +
                "                console.error('Error al añadir mejora:', error);\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        function flashUpgradeEffect(type) {\n" +
                "            const tower = document.getElementById('tower');\n" +
                "            tower.style.animation = 'none';\n" +
                "            setTimeout(() => {\n" +
                "                tower.style.animation = 'attackRecoil 0.6s ease-in-out';\n" +
                "            }, 10);\n" +
                "        }\n" +
                "        \n" +
                "        function createUpgradeParticles(type) {\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            const colors = {\n" +
                "                rapidfire: '#ff6b6b',\n" +
                "                freeze: '#4ecdc4',\n" +
                "                shield: '#ffd93d',\n" +
                "                gold: '#ffd700'\n" +
                "            };\n" +
                "            \n" +
                "            for (let i = 0; i < 12; i++) {\n" +
                "                const particle = document.createElement('div');\n" +
                "                particle.style.position = 'absolute';\n" +
                "                particle.style.width = '6px';\n" +
                "                particle.style.height = '6px';\n" +
                "                particle.style.background = colors[type] || '#fff';\n" +
                "                particle.style.borderRadius = '50%';\n" +
                "                particle.style.left = '50%';\n" +
                "                particle.style.top = '50%';\n" +
                "                particle.style.pointerEvents = 'none';\n" +
                "                particle.style.zIndex = '40';\n" +
                "                particle.style.animation = `particleBurst${i} 1s ease-out forwards`;\n" +
                "                \n" +
                "                const angle = (i / 12) * Math.PI * 2;\n" +
                "                const distance = 100;\n" +
                "                const keyframes = `\n" +
                "                    @keyframes particleBurst${i} {\n" +
                "                        0% { transform: translate(-50%, -50%) scale(1); opacity: 1; }\n" +
                "                        100% { transform: translate(-50%, -50%) translate(${Math.cos(angle) * distance}px, ${Math.sin(angle) * distance}px) scale(0); opacity: 0; }\n" +
                "                    }\n" +
                "                `;\n" +
                "                \n" +
                "                const style = document.createElement('style');\n" +
                "                style.textContent = keyframes;\n" +
                "                document.head.appendChild(style);\n" +
                "                \n" +
                "                gameMap.appendChild(particle);\n" +
                "                setTimeout(() => {\n" +
                "                    particle.remove();\n" +
                "                    style.remove();\n" +
                "                }, 1000);\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        function spawnEnemies() {\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            \n" +
                "            // Crear 4-6 enemigos aleatorios\n" +
                "            const numEnemies = Math.floor(Math.random() * 3) + 4;\n" +
                "            \n" +
                "            for (let i = 0; i < numEnemies; i++) {\n" +
                "                const enemy = document.createElement('div');\n" +
                "                enemy.className = 'enemy';\n" +
                "                enemy.id = 'enemy-' + enemyId++;\n" +
                "                enemy.textContent = '👹';\n" +
                "                \n" +
                "                // Posiciones más variadas\n" +
                "                const positions = [\n" +
                "                    { left: '15%', top: '20%' },\n" +
                "                    { left: '75%', top: '25%' },\n" +
                "                    { left: '20%', top: '70%' },\n" +
                "                    { left: '80%', top: '65%' },\n" +
                "                    { left: '45%', top: '15%' },\n" +
                "                    { left: '35%', top: '80%' }\n" +
                "                ];\n" +
                "                \n" +
                "                const pos = positions[i % positions.length];\n" +
                "                enemy.style.left = pos.left;\n" +
                "                enemy.style.top = pos.top;\n" +
                "                \n" +
                "                enemy.onclick = () => attackEnemy(enemy);\n" +
                "                \n" +
                "                gameMap.appendChild(enemy);\n" +
                "                enemies.push({\n" +
                "                    element: enemy,\n" +
                "                    health: 35,\n" +
                "                    maxHealth: 35,\n" +
                "                    frozen: false,\n" +
                "                    frozenTime: 0\n" +
                "                });\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        async function attack() {\n" +
                "            const tower = document.getElementById('tower');\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            \n" +
                "            // Animación de ataque\n" +
                "            tower.classList.add('attacking');\n" +
                "            setTimeout(() => tower.classList.remove('attacking'), 200);\n" +
                "            \n" +
                "            // Obtener estadísticas actuales\n" +
                "            const response = await fetch('/api/stats');\n" +
                "            const stats = await response.json();\n" +
                "            \n" +
                "            // Encontrar enemigo más cercano\n" +
                "            const towerRect = tower.getBoundingClientRect();\n" +
                "            const gameMapRect = gameMap.getBoundingClientRect();\n" +
                "            \n" +
                "            let closestEnemy = null;\n" +
                "            let minDistance = Infinity;\n" +
                "            \n" +
                "            enemies.forEach(enemy => {\n" +
                "                if (enemy.health > 0) {\n" +
                "                    const enemyRect = enemy.element.getBoundingClientRect();\n" +
                "                    const distance = Math.sqrt(\n" +
                "                        Math.pow(towerRect.left - enemyRect.left, 2) +\n" +
                "                        Math.pow(towerRect.top - enemyRect.top, 2)\n" +
                "                    );\n" +
                "                    \n" +
                "                    if (distance < minDistance) {\n" +
                "                        minDistance = distance;\n" +
                "                        closestEnemy = enemy;\n" +
                "                    }\n" +
                "                }\n" +
                "            });\n" +
                "            \n" +
                "            if (closestEnemy) {\n" +
                "                attackEnemy(closestEnemy.element);\n" +
                "            } else {\n" +
                "                addCombatLog('❌ No hay enemigos en rango');\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        function attackEnemy(enemyElement) {\n" +
                "            const enemy = enemies.find(e => e.element === enemyElement);\n" +
                "            if (!enemy || enemy.health <= 0) return;\n" +
                "            \n" +
                "            // Obtener daño actual\n" +
                "            const damage = parseInt(document.getElementById('damage').textContent);\n" +
                "            \n" +
                "            // Crear proyectil\n" +
                "            createProjectile(enemyElement);\n" +
                "            \n" +
                "            // Aplicar daño\n" +
                "            enemy.health -= damage;\n" +
                "            \n" +
                "            // Efecto visual de golpe\n" +
                "            enemyElement.classList.add('hit');\n" +
                "            setTimeout(() => enemyElement.classList.remove('hit'), 300);\n" +
                "            \n" +
                "            // Texto de daño\n" +
                "            createDamageText(enemyElement, damage);\n" +
                "            \n" +
                "            // Verificar mejoras especiales\n" +
                "            const description = document.getElementById('description').textContent;\n" +
                "            \n" +
                "            if (description.includes('Congelación')) {\n" +
                "                applyFreezeEffect(enemyElement);\n" +
                "                enemy.frozen = true;\n" +
                "                enemy.frozenTime = 4; // 4 segundos\n" +
                "            }\n" +
                "            \n" +
                "            // Verificar si el enemigo muere\n" +
                "            if (enemy.health <= 0) {\n" +
                "                enemyElement.classList.add('dead');\n" +
                "                enemyElement.textContent = '💀';\n" +
                "                addCombatLog('💀 Enemigo derrotado');\n" +
                "                \n" +
                "                // Respawn después de 4 segundos\n" +
                "                setTimeout(() => {\n" +
                "                    respawnEnemy(enemy);\n" +
                "                }, 4000);\n" +
                "            } else {\n" +
                "                const healthPercent = (enemy.health / enemy.maxHealth) * 100;\n" +
                "                addCombatLog('⚔️ Golpe: ' + damage + ' daño (' + enemy.health + ' HP - ' + Math.round(healthPercent) + '%)');\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        function createProjectile(target) {\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            const tower = document.getElementById('tower');\n" +
                "            \n" +
                "            const projectile = document.createElement('div');\n" +
                "            projectile.className = 'projectile';\n" +
                "            \n" +
                "            // Verificar si tiene mejora rápida\n" +
                "            if (document.getElementById('description').textContent.includes('Disparo rápido')) {\n" +
                "                projectile.classList.add('rapid');\n" +
                "            }\n" +
                "            \n" +
                "            const towerRect = tower.getBoundingClientRect();\n" +
                "            const gameMapRect = gameMap.getBoundingClientRect();\n" +
                "            \n" +
                "            projectile.style.left = (towerRect.left - gameMapRect.left + 75) + 'px';\n" +
                "            projectile.style.top = (towerRect.bottom - gameMapRect.top - 75) + 'px';\n" +
                "            \n" +
                "            gameMap.appendChild(projectile);\n" +
                "            setTimeout(() => projectile.remove(), 1000);\n" +
                "        }\n" +
                "        \n" +
                "        function applyFreezeEffect(target) {\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            const freezeEffect = document.createElement('div');\n" +
                "            freezeEffect.className = 'freeze-effect';\n" +
                "            \n" +
                "            const rect = target.getBoundingClientRect();\n" +
                "            const gameMapRect = gameMap.getBoundingClientRect();\n" +
                "            \n" +
                "            freezeEffect.style.left = (rect.left - gameMapRect.left + rect.width/2 - 20) + 'px';\n" +
                "            freezeEffect.style.top = (rect.top - gameMapRect.top + rect.height/2 - 20) + 'px';\n" +
                "            \n" +
                "            gameMap.appendChild(freezeEffect);\n" +
                "            setTimeout(() => freezeEffect.remove(), 1200);\n" +
                "            \n" +
                "            target.classList.add('frozen');\n" +
                "            setTimeout(() => target.classList.remove('frozen'), 4000);\n" +
                "        }\n" +
                "        \n" +
                "        function createDamageText(target, damage) {\n" +
                "            const gameMap = document.getElementById('gameMap');\n" +
                "            const damageText = document.createElement('div');\n" +
                "            damageText.className = 'damage-text';\n" +
                "            damageText.textContent = '-' + damage;\n" +
                "            \n" +
                "            const rect = target.getBoundingClientRect();\n" +
                "            const gameMapRect = gameMap.getBoundingClientRect();\n" +
                "            \n" +
                "            damageText.style.left = (rect.left - gameMapRect.left + rect.width/2) + 'px';\n" +
                "            damageText.style.top = (rect.top - gameMapRect.top) + 'px';\n" +
                "            \n" +
                "            gameMap.appendChild(damageText);\n" +
                "            setTimeout(() => damageText.remove(), 1200);\n" +
                "        }\n" +
                "        \n" +
                "        function respawnEnemy(enemy) {\n" +
                "            enemy.health = enemy.maxHealth;\n" +
                "            enemy.frozen = false;\n" +
                "            enemy.frozenTime = 0;\n" +
                "            \n" +
                "            enemy.element.classList.remove('dead', 'frozen');\n" +
                "            enemy.element.textContent = '👹';\n" +
                "            enemy.element.style.opacity = '1';\n" +
                "            \n" +
                "            // Nueva posición aleatoria\n" +
                "            enemy.element.style.left = (Math.random() * 70 + 15) + '%';\n" +
                "            enemy.element.style.top = (Math.random() * 60 + 15) + '%';\n" +
                "            \n" +
                "            addCombatLog('🔄 Enemigo respawneado');\n" +
                "        }\n" +
                "        \n" +
                "        function addCombatLog(message) {\n" +
                "            combatLog.push(message);\n" +
                "            if (combatLog.length > 12) {\n" +
                "                combatLog.shift();\n" +
                "            }\n" +
                "            \n" +
                "            const logElement = document.getElementById('combatLog');\n" +
                "            logElement.innerHTML = combatLog.map(entry => \n" +
                "                '<div class=\"combat-entry\">' + entry + '</div>'\n" +
                "            ).join('');\n" +
                "            logElement.classList.add('active');\n" +
                "            \n" +
                "            // Auto-scroll\n" +
                "            logElement.scrollTop = logElement.scrollHeight;\n" +
                "        }\n" +
                "        \n" +
                "        async function resetTower() {\n" +
                "            try {\n" +
                "                const response = await fetch('/api/reset');\n" +
                "                const data = await response.json();\n" +
                "                \n" +
                "                if (data.success) {\n" +
                "                    towerLevel = 1;\n" +
                "                    updateStats();\n" +
                "                    combatLog = [];\n" +
                "                    document.getElementById('combatLog').innerHTML = '';\n" +
                "                    document.getElementById('combatLog').classList.remove('active');\n" +
                "                    \n" +
                "                    // Limpiar efectos visuales\n" +
                "                    document.querySelectorAll('.gold-sparkle').forEach(el => el.remove());\n" +
                "                    \n" +
                "                    addCombatLog('🔄 Torre reiniciada');\n" +
                "                }\n" +
                "            } catch (error) {\n" +
                "                console.error('Error al reiniciar:', error);\n" +
                "            }\n" +
                "        }\n" +
                "        \n" +
                "        // Actualizar estado de congelación cada segundo\n" +
                "        setInterval(() => {\n" +
                "            enemies.forEach(enemy => {\n" +
                "                if (enemy.frozen && enemy.frozenTime > 0) {\n" +
                "                    enemy.frozenTime--;\n" +
                "                    if (enemy.frozenTime <= 0) {\n" +
                "                        enemy.frozen = false;\n" +
                "                        enemy.element.classList.remove('frozen');\n" +
                "                    }\n" +
                "                }\n" +
                "            });\n" +
                "        }, 1000);\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
    }
}
