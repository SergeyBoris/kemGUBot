package web;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.sql.SQLException;
import java.util.Map;

public class GigaChatBot extends TelegramLongPollingBot {
    private final PdfScraper pdfScraper = new PdfScraper();
    private final DatabaseManager databaseManager= new DatabaseManager();



    private static final String GIGACHAT_URL = "https://api.deepseek.com/v1/chat/completions";


    @Override
    public String getBotUsername() {
        return Constants.BOT_USERNAME;
    }

    @Override
    public String getBotToken() {
        return Constants.BOT_TOKEN;
    }

    @Override
    public void onUpdateReceived(Update update) {// ждем сообщения в бот

        if (update.hasMessage() && update.getMessage().hasText()) {// получили сообщение проверяем что это текст
            String userMessage = update.getMessage().getText(); // сохраняем текст сообщения в строку
            String chatId = update.getMessage().getChatId().toString(); // сохраняем в строку ID того кто отправил нам сообщение чтобы ответить потом именно ему
            System.out.println(userMessage); // выводим в консоль сообщение после всех замен (для дебага, можно убрать на релизе)
            if (userMessage.equals(Constants.ANALYZE_COMMAND)) {
                sendMessage(chatId, "Анализ займёт много времени, я сообщу как закончу");
                sendMessage(chatId, pdfScraper.startScrapPdf(databaseManager, this));
            }

            userMessage = userMessage.replaceAll("\n", " "); // заменяем перенос строк пробелами
            userMessage = userMessage.replaceAll("\"", " "); // заменяем спецсимволы пробелами (хотя по хорошему надо бы наверно экранировать их)
            try {
                StringBuilder req = new StringBuilder();
                Map<String, String> fileNameToTextMap = databaseManager.getFileNameToTextMap();
                for (String key : fileNameToTextMap.keySet()) {
                    req.append(key).append(": ").append(fileNameToTextMap.get(key)).append("\n");
                }
                String response = getGigaChatResponse(userMessage,req.toString(),false);
                sendMessage(chatId, response.toString());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }


        }
    }

    public String getGigaChatResponse(String text, String dbText, Boolean addToBase) throws SQLException {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(130, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(130, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(130, java.util.concurrent.TimeUnit.SECONDS)
                .build();
        ObjectMapper objectMapper = new ObjectMapper();

        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("model", "deepseek-chat");
        payload.put("stream", false);

        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode message = objectMapper.createObjectNode();
        message.put("role", "user");

        if(!dbText.equals("")&& !addToBase) {
            message.put("content",  text + "в каком файле найдется ответ?  " + dbText);
        }else if(!dbText.equals("")&& addToBase) {
            message.put("content",  text  + dbText);
        }
        else{
            message.put("content",  text);
        }
        messages.add(message);

        payload.set("messages", messages);

        Request request = new Request.Builder()
                .url("https://api.deepseek.com/v1/chat/completions")
                .post(RequestBody.create(payload.toString(), MediaType.parse("application/json")))
                .addHeader("Authorization", "Bearer " + Constants.GIGACHAT_API_KEY)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.body().string());
                return jsonNode.get("choices").get(0).get("message").get("content").asText();
            }
            System.out.println(response);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "❌ Ошибка при обработке запроса.";
    }
    private void sendMessage(String chatId, String text) { // метод отправки сообщения в бот стандартная реализация
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}