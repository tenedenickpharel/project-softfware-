
package de.ostfalia.application.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

import de.ostfalia.application.views.talsperren.ListTalsperren;
import de.ostfalia.application.views.ampel.LightAdapterView;

public class BasicLayout extends AppLayout {

    private final H1 title = new H1("Seitentitel");

    private final VerticalLayout navigation =
            new VerticalLayout();

    private final RouterLink talsperrenLink =
            new RouterLink(
                    "Talsperren",
                    ListTalsperren.class
            );

    private final RouterLink ampelLink =
            new RouterLink(
                    "Ampelsteuerung",
                    LightAdapterView.class
            );

    public BasicLayout() {

        // Standardnavigation für Talsperren
        addToDrawer(createNav());

        DrawerToggle toggle = new DrawerToggle();

        title.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        HorizontalLayout header =
                new HorizontalLayout(toggle, title);

        header.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        header.setSpacing(false);

        addToNavbar(header);
    }

    // Weißes Standardmenü
    public Component createNav() {

        navigation.setWidthFull();

        navigation.add(
                talsperrenLink,
                ampelLink
        );

        return navigation;
    }

    // Dunkelblaues Menü nur für Ampelsteuerung
    protected void enableAmpelMenuStyle() {

        getElement().getStyle()
                .set(
                        "--vaadin-app-layout-drawer-width",
                        "240px"
                );

        navigation.removeAll();

        navigation.setWidthFull();
        navigation.setPadding(false);
        navigation.setSpacing(false);

        navigation.getStyle()
                .set("background-color", "#0E2344")
                .set("min-height", "100vh")
                .set("padding", "24px 12px")
                .set("box-sizing", "border-box")
                .set("gap", "12px");

        // Titel oben im Seitenmenü
        H2 brand = new H2("G22 – HarzApp");

        brand.getStyle()
                .set("color", "#ffffff")
                .set("font-size", "21px")
                .set("font-weight", "700")
                .set("margin", "0 0 20px 8px");

        // Navigationstexte mit Symbolen
        talsperrenLink.setText("≋  Talsperren");
        ampelLink.setText("▣  Ampelsteuerung");

        // Gemeinsame Darstellung
        styleNavLink(talsperrenLink);
        styleNavLink(ampelLink);

        // Talsperren: normaler Menüpunkt
        talsperrenLink.getStyle()
                .set("background-color", "transparent")
                .set("color", "#ffffff");

        // Ampelsteuerung: aktiver Menüpunkt
        ampelLink.getStyle()
                .set("background-color", "#1763D5")
                .set("color", "#ffffff")
                .set("font-weight", "700");

        navigation.add(
                brand,
                talsperrenLink,
                ampelLink
        );
    }

    // Gemeinsames Design für die Navigationslinks
    private void styleNavLink(RouterLink link) {

        link.getStyle()
                .set("display", "block")
                .set("width", "100%")
                .set("padding", "15px 14px")
                .set("border-radius", "10px")
                .set("text-decoration", "none")
                .set("font-size", "15px")
                .set("box-sizing", "border-box");
    }

    public H1 getTitle() {
        return title;
    }
}
