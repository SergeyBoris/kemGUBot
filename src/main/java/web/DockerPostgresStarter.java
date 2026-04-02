package web;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class DockerPostgresStarter {

    public static void main(String[] args) {
        startOrRestartPostgres();
    }

    public static void startOrRestartPostgres() {
        String containerName = Constants.CONTAINER_NAME;
        String password = Constants.DB_PASSWORD;

        try {
            if (isContainerRunning(containerName)) {
                System.out.println("ℹ️ Контейнер уже запущен, ничего не делаем.");
                return;
            }

            if (isContainerExists(containerName)) {
                System.out.println("⚡ Контейнер существует, но остановлен. Запускаем его...");
                ProcessBuilder startProcessBuilder = new ProcessBuilder("docker", "start", containerName);
                startProcessBuilder.inheritIO();
                Process startProcess = startProcessBuilder.start();
                int startExitCode = startProcess.waitFor();
                if (startExitCode == 0) {
                    System.out.println("✅ Контейнер успешно запущен.");
                } else {
                    System.out.println("❌ Ошибка запуска контейнера. Код: " + startExitCode);
                }
                return;
            }

            System.out.println("🚀 Контейнер не найден. Создаем новый...");
            String[] runCommand = {
                    "docker", "run",
                    "--name", containerName,
                    "-e", "POSTGRES_PASSWORD=" + password,
                    "-p", "5432:5432",
                    "-d",
                    "postgres"
            };
            ProcessBuilder runProcessBuilder = new ProcessBuilder(runCommand);
            runProcessBuilder.inheritIO();
            Process runProcess = runProcessBuilder.start();
            int runExitCode = runProcess.waitFor();
            if (runExitCode == 0) {
                System.out.println("✅ Новый контейнер PostgreSQL запущен!");
            } else {
                System.out.println("❌ Ошибка запуска нового контейнера. Код: " + runExitCode);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static boolean isContainerRunning(String containerName) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("docker", "ps", "--filter", "name=" + containerName, "--format", "{{.Names}}");
        Process process = pb.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line = reader.readLine();

        process.waitFor();
        return line != null && line.trim().equals(containerName);
    }

    private static boolean isContainerExists(String containerName) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder("docker", "ps", "-a", "--filter", "name=" + containerName, "--format", "{{.Names}}");
        Process process = pb.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line = reader.readLine();

        process.waitFor();
        return line != null && line.trim().equals(containerName);
    }
}