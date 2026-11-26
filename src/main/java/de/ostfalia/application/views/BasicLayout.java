
package de.ostfalia.application.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouterLink;

import de.ostfalia.application.views.ampel.LightAdapterView;
import de.ostfalia.application.views.talsperren.ListTalsperren;
import de.ostfalia.application.views.bike.BikeDashboardView;

public class BasicLayout extends AppLayout
        implements AfterNavigationObserver {

    private final H1 title = new H1("G22 - HarzApp");

    private final VerticalLayout navigation =
            new VerticalLayout();

    private final RouterLink talsperrenLink =
            new RouterLink(
                    "Talsperren",
                    ListTalsperren.class);

    private final RouterLink ampelLink =
            new RouterLink(
                    "Ampelsteuerung",
                    LightAdapterView.class);

    private final RouterLink bikeLink =
            new RouterLink(
                    "Bike-Dashboard",
                    BikeDashboardView.class);

    public BasicLayout() {

        addToDrawer(createNav());

        DrawerToggle toggle = new DrawerToggle();

        title.getStyle()
                .set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        HorizontalLayout header =
                new HorizontalLayout(toggle, title);

        header.setAlignItems(
                FlexComponent.Alignment.CENTER);

        header.setSpacing(false);

        addToNavbar(header);

        // Dunkelblaues Menü für alle Seiten
        enableAmpelMenuStyle();
    }

    public Component createNav() {

        navigation.setWidthFull();

        navigation.add(
                talsperrenLink,
                ampelLink,
                bikeLink
        );

        return navigation;
    }

    // Bestehende Methode bleibt erhalten,
    // damit bisherige Aufrufe weiter funktionieren.
    protected void enableAmpelMenuStyle() {

        getElement().getStyle()
                .set("--vaadin-app-layout-drawer-width",
                        "240px");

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

        H2 brand = new H2("G22 - HarzApp");

        brand.getStyle()
                .set("color", "#ffffff")
                .set("font-size", "21px")
                .set("font-weight", "700")
                .set("margin", "0 0 20px 8px");

        talsperrenLink.setText("≋  Talsperren");
        ampelLink.setText("▣  Ampelsteuerung");
        bikeLink.setText("🚲  Bike-Dashboard");

        styleNavLink(talsperrenLink);
        styleNavLink(ampelLink);
        styleNavLink(bikeLink);

        navigation.add(
                brand,
                talsperrenLink,
                ampelLink,
                bikeLink
        );
    }

    private void styleNavLink(RouterLink link) {

        link.getStyle()
                .set("display", "block")
                .set("width", "100%")
                .set("padding", "15px 14px")
                .set("border-radius", "10px")
                .set("text-decoration", "none")
                .set("font-size", "15px")
                .set("box-sizing", "border-box")
                .set("background-color", "transparent")
                .set("color", "#ffffff")
                .set("font-weight", "400");
    }

    // Aktuelle Seite im Menü hervorheben
    @Override
    public void afterNavigation(AfterNavigationEvent event) {

        boolean talsperrenActive =
                event.getActiveChain().stream()
                        .anyMatch(component ->
                                component instanceof ListTalsperren);

        boolean ampelActive =
                event.getActiveChain().stream()
                        .anyMatch(component ->
                                component instanceof LightAdapterView);

        boolean bikeActive =
                event.getActiveChain().stream()
                        .anyMatch(component ->
                                component instanceof BikeDashboardView);

        highlightLink(
                talsperrenLink,
                talsperrenActive);

        highlightLink(
                ampelLink,
                ampelActive);

        highlightLink(
                bikeLink,
                bikeActive);
    }

    private void highlightLink(
            RouterLink link,
            boolean active) {

        link.getStyle()
                .set("background-color",
                        active ? "#1763D5" : "transparent")
                .set("color", "#ffffff")
                .set("font-weight",
                        active ? "700" : "400");
    }

    public H1 getTitle() {
        return title;
    }
}
