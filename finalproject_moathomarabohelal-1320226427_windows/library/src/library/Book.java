package library;

public class Book {
    private String bookCode, title, author, currency, webUrl, imagePath, productionDate;
    private double purchasingPrice, totalPrice;
    private int quantity;

    public Book(String bookCode, String title, String author, double purchasingPrice, String currency, int quantity, double totalPrice, String webUrl, String imagePath, String productionDate) {
        this.bookCode = bookCode; this.title = title; this.author = author;
        this.purchasingPrice = purchasingPrice; this.currency = currency; this.quantity = quantity;
        this.totalPrice = totalPrice; this.webUrl = webUrl; this.imagePath = imagePath; this.productionDate = productionDate;
    }

    public String getBookCode() { return bookCode; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public double getPurchasingPrice() { return purchasingPrice; }
    public String getCurrency() { return currency; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getWebUrl() { return webUrl; }
    public String getImagePath() { return imagePath; }
    public String getProductionDate() { return productionDate; }
}


