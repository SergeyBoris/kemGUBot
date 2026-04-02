package web;
import net.sourceforge.tess4j.Tesseract;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;

public class PdfScraper {


    public String startScrapPdf(DatabaseManager db, GigaChatBot bot) {
        String baseUrl = Constants.URL_TO_PARSE;
        try {
            // Загружаем HTML страницу
            Document doc = Jsoup.connect(baseUrl).get();

            // Получаем все ссылки на PDF
            Elements links = doc.select(Constants.SEARCH_MASK);
            System.out.println("Найдено PDF файлов: " + links.size());

            for (Element link : links) {
                String fileName = link.attr("href");
                String simpleFileName = fileName.substring(fileName.lastIndexOf("/") + 1);

                if(!db.getFileName(simpleFileName)) {
                String fileUrl = Constants.START_URL_FOR_GENERATE_PATH_TO_DOWNLOADED_FILE + fileName;
                System.out.println("Скачиваем: " + fileUrl);

                // Скачиваем файл

                try {

                    File pdfFile = downloadPdf(fileUrl, fileName);
                    // Извлекаем текст из PDF
                    String text = extractSmartText(pdfFile);
                    String gigaChatResponse = bot.getGigaChatResponse("О чем этот текст? ", text, true);
                    db.saveDocument(simpleFileName,text, gigaChatResponse, Constants.PATH_TO_SAVED_PDF + fileName);
                    System.out.println("Содержимое файла:\n" + text);
                    System.out.println("----- КОНЕЦ ФАЙЛА -----\n");
                }catch (IOException e){
                    System.out.println("кривая ссылка");
                    e.printStackTrace();
                }

                }else {
                    System.out.println("Файл найден в базе, пропущен");
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Ошибка " + e.getMessage();
        }
        return "Анализ сайта завершён, база обновлена";
    }

    // Скачивание PDF
    private static File downloadPdf(String fileUrl, String fileName) throws IOException {
        URL url = new URL(fileUrl);
        InputStream in = url.openStream();
        File file = new File("pdfs" + "/" + fileName);
        file.getParentFile().mkdirs();
        OutputStream out = new FileOutputStream(file);

        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1)
            out.write(buffer, 0, bytesRead);

        in.close();
        out.close();

        return file;
    }

    // Извлечение текста
    public static String extractSmartText(File pdfFile) throws Exception {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            // 1. Пытаемся извлечь текст стандартным способом
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            if (text != null && text.trim().length() > 100) {
                return text; // текст извлечен успешно
            }

            // 2. Иначе — fallback на OCR
            System.out.println("📄 Малый объём текста — включаем OCR...");

            PDFRenderer renderer = new PDFRenderer(document);
            Tesseract tesseract = new Tesseract();
            String resourcesPath = PdfScraper.class.getClassLoader().getResource("").getPath();
            resourcesPath = resourcesPath.substring(1);


            tesseract.setDatapath(resourcesPath + Constants.PATH_TO_TESSDATA); // укажи путь к папке tessdata
            tesseract.setLanguage(Constants.RECOGNITION_LANGUAGE);  // если нужен русский и английский

            StringBuilder ocrText = new StringBuilder();

            for (int i = 0; i < document.getNumberOfPages(); i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, 300);
                File tempFile = new File("temp_page_" + i + ".png");
                ImageIO.write(image, "png", tempFile);

                String pageText = tesseract.doOCR(tempFile);
                ocrText.append(pageText).append("\n");

                tempFile.delete(); // удаляем временное изображение
            }

            return ocrText.toString();
        }
    }
}