package ca.hccis.fortnite.entity;

/**
 * Entity class to hold one item from shop api.
 *
 * @author Claude
 * @since 20261207
 */
public class ShopItemView {
    private String name;
    private String description;
    private int price;
    private String imageUrl;
    private int regularPrice;
    private String banner;
    private String section;
    private String includes;
    private int sectionRank;
    private boolean wide;
    private String type;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getRegularPrice() {return regularPrice;}
    public void setRegularPrice(int regularPrice) {this.regularPrice = regularPrice;}
    public String getBanner() {return banner;}
    public void setBanner(String banner) {this.banner = banner;}
    public String getSection() {return section;}
    public void setSection(String section) {this.section = section;}
    public String getIncludes() {return includes;}
    public void setIncludes(String includes) {this.includes = includes;}
    public int getSectionRank() { return sectionRank; }
    public void setSectionRank(int sectionRank) { this.sectionRank = sectionRank; }
    public boolean isWide() { return wide; }
    public void setWide(boolean wide) { this.wide = wide; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

}