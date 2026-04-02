package web;

public class Constants {

    public static final String DB_ADDRESS = "jdbc:postgresql://localhost:5432/";
    public static final String DB_USER = "postgres";
    public static final String DB_PASSWORD = "postgres";
    public static final String LB_SCRIPT_FILE = "changelog.xml";
    public static final String URL_TO_PARSE = "https://kemsu.ru/university/documents";
    public static final String SEARCH_MASK = "a[href$=.pdf]";
    public static final String START_URL_FOR_GENERATE_PATH_TO_DOWNLOADED_FILE = "https://kemsu.ru";
    public static final String PATH_TO_TESSDATA = "tessdata";
    public static final String RECOGNITION_LANGUAGE = "rus+eng";
    public static final String ANALYZE_COMMAND = "/analyze";
    public static final String BOT_TOKEN = "";
    public static final String BOT_USERNAME = "";
    public static final String GIGACHAT_API_KEY = "";
    public static final int WAIT_DOCKER_CONTAINER_START_MILIS = 5000;
    public static final String PATH_TO_SAVED_PDF = "pdfs";
    public static final String CONTAINER_NAME = "kemgu";

}
