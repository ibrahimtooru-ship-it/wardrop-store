package kz.wardrop.presentation.ui;

import kz.wardrop.application.builder.ProductBuilder;
import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Jacket;
import kz.wardrop.domain.entity.Jeans;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.entity.TShirt;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.CardLayout;
import java.awt.Component;

/** Форма товара. Поле «Особенность» меняется в зависимости от типа (наследника Product). */
public class ProductForm {
    private static final String[] SIZES = {"XS", "S", "M", "L", "XL", "XXL", "28", "30", "32", "34", "36"};

    private final JComboBox<ProductType> typeBox = new JComboBox<>(ProductType.values());
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> sizeBox = new JComboBox<>(SIZES);
    private final JTextField priceField = new JTextField();
    private final JTextField stockField = new JTextField("0");
    private final JCheckBox longSleeveBox = new JCheckBox("Длинный рукав");
    private final JComboBox<String> fitBox = new JComboBox<>(new String[]{"slim", "regular", "wide"});
    private final JCheckBox waterproofBox = new JCheckBox("Водонепроницаемая");
    private final JCheckBox hoodBox = new JCheckBox("С капюшоном", true);
    private final CardLayout featureCards = new CardLayout();
    private final JPanel featurePanel = new JPanel(featureCards);
    private final FormDialog form = new FormDialog();
    private final int id;
    private Product result;

    public ProductForm(Product product) {
        this.id = product == null ? 0 : product.getId();
        sizeBox.setEditable(true);
        sizeBox.setSelectedItem("M");
        AppStyle.styleComboBox(fitBox);
        AppStyle.styleCheckBox(longSleeveBox);
        AppStyle.styleCheckBox(waterproofBox);
        AppStyle.styleCheckBox(hoodBox);

        featurePanel.setOpaque(false);
        featurePanel.add(longSleeveBox, ProductType.TSHIRT.name());
        featurePanel.add(fitBox, ProductType.JEANS.name());
        featurePanel.add(waterproofBox, ProductType.JACKET.name());
        featurePanel.add(hoodBox, ProductType.HOODIE.name());
        typeBox.addActionListener(e -> featureCards.show(featurePanel, ((ProductType) typeBox.getSelectedItem()).name()));

        if (product != null) {
            typeBox.setSelectedItem(product.getType());
            nameField.setText(product.getName());
            sizeBox.setSelectedItem(product.getSize());
            priceField.setText(String.valueOf(Math.round(product.getPrice())));
            stockField.setText(String.valueOf(product.getStock()));
            if (product instanceof TShirt) {
                longSleeveBox.setSelected(((TShirt) product).isLongSleeve());
            } else if (product instanceof Jeans) {
                fitBox.setSelectedItem(((Jeans) product).getFit());
            } else if (product instanceof Jacket) {
                waterproofBox.setSelected(((Jacket) product).isWaterproof());
            } else if (product instanceof Hoodie) {
                hoodBox.setSelected(((Hoodie) product).hasHood());
            }
        }
        featureCards.show(featurePanel, ((ProductType) typeBox.getSelectedItem()).name());

        form.addField("Тип *", typeBox);
        form.addField("Название *", nameField);
        form.addField("Размер *", sizeBox);
        form.addField("Цена, тг. *", priceField);
        form.addField("Остаток, шт. *", stockField);
        form.addField("Особенность", featurePanel);
        form.addHint("Товар создаётся через ProductBuilder как TShirt, Jeans, Jacket или Hoodie");
    }

    public Product show(Component parent, String title) {
        return form.show(parent, title, this::validateAndBuild) ? result : null;
    }

    private String validateAndBuild() {
        String error = Validation.firstError(
                Validation.required(nameField.getText(), "Название"),
                Validation.required(priceField.getText(), "Цена"),
                Validation.required(stockField.getText(), "Остаток"));
        if (error != null) {
            return error;
        }
        Double price = Validation.parsePositive(priceField.getText());
        if (price == null) {
            return "Цена должна быть числом больше 0. Например: 24990";
        }
        Integer stock = Validation.parseNonNegativeInt(stockField.getText());
        if (stock == null) {
            return "Остаток должен быть целым числом, не меньше 0.";
        }
        Object size = sizeBox.getEditor().getItem();
        try {
            // Паттерн Builder: собираем товар по шагам
            result = new ProductBuilder()
                    .id(id)
                    .type((ProductType) typeBox.getSelectedItem())
                    .name(nameField.getText())
                    .size(size == null ? "" : size.toString())
                    .price(price)
                    .stock(stock)
                    .longSleeve(longSleeveBox.isSelected())
                    .fit((String) fitBox.getSelectedItem())
                    .waterproof(waterproofBox.isSelected())
                    .hasHood(hoodBox.isSelected())
                    .build();
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }
}
