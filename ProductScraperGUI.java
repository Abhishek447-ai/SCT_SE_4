import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

public class ProductScraperGUI extends JFrame {
    private JTextField urlField;
    private JButton scrapeButton;

    public ProductScraperGUI() {
        setTitle("Product Info Scraper");
        setSize(500, 150);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        urlField = new JTextField("http://books.toscrape.com", 30);
        scrapeButton = new JButton("Scrape and Save to CSV");

        add(new JLabel("Enter URL:"));
        add(urlField);
        add(scrapeButton);

        scrapeButton.addActionListener(e -> {
            String url = urlField.getText();
            scrapeData(url);
        });

        setVisible(true);
    }

    private void scrapeData(String url) {
        try {
            Document doc = Jsoup.connect(url).get();
            Elements products = doc.select(".product_pod");

            ArrayList<String[]> data = new ArrayList<>();
            data.add(new String[] { "Name", "Price", "Rating" });

            for (Element product : products) {
                String name = product.select("h3 a").attr("title");
                String price = product.select(".price_color").text();
                String ratingClass = product.select(".star-rating").attr("class");
                String rating = ratingClass.replace("star-rating", "").trim();

                data.add(new String[] { name, price, rating });
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter("products.csv"))) {
                for (String[] row : data) {
                    writer.println(String.join(",", row));
                }
                JOptionPane.showMessageDialog(this, "Scraping done! File: products.csv");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Scraping failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProductScraperGUI::new);
    }
}
