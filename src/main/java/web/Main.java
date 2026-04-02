package web;

import liquibase.Scope;
import liquibase.command.CommandScope;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
// главный класс программы, запускающий
public class Main {

    public static void main(String[] args) throws Exception {
        DockerPostgresStarter.startOrRestartPostgres();
        System.out.println("Ожидаем запуск контейнера БД " + Constants.WAIT_DOCKER_CONTAINER_START_MILIS);
        Thread.sleep(Constants.WAIT_DOCKER_CONTAINER_START_MILIS);
        System.out.println("Running Liquibase...");

        Scope.child(Scope.Attr.resourceAccessor, new ClassLoaderResourceAccessor(), () -> {
            CommandScope update = new CommandScope("update");

            update.addArgumentValue("changelogFile", Constants.LB_SCRIPT_FILE);
            update.addArgumentValue("url", Constants.DB_ADDRESS);
            update.addArgumentValue("username", Constants.DB_USER);
            update.addArgumentValue("password", Constants.DB_PASSWORD);

            update.execute();
        });

        System.out.println("Running Liquibase...DONE");

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class); //Создаётся объект TelegramBotsApi, который управляет ботом.
//            Используется DefaultBotSession — это стандартная реализация сессии для соединения с серверами Telegram.

            botsApi.registerBot(new GigaChatBot());  // регистрируем нашего бота все данные бота в классе GigaChatBot()
            System.out.println("🤖 Бот запущен..."); // выводим сообщение в консоль для понимания что бот заработал
        } catch (TelegramApiException e) { // перехватываем возможные ошибки при инициализации, регистрации бота
            e.printStackTrace(); // выводим ошибку в консоль если перехватили
        }
    }
}