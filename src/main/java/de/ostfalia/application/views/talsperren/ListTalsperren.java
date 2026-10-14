package de.ostfalia.application.views.talsperren;

import de.ostfalia.application.data.entity.Talsperre;
import de.ostfalia.application.data.service.TalsperrenService;
import de.ostfalia.application.views.BasicLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route("/")
public class ListTalsperren extends BasicLayout {
    private TalsperrenService service;
    private Grid<Talsperre> grid = new Grid<>(Talsperre.class, false);

    ListTalsperren(){
        this.service = new TalsperrenService();
        createContent();
        this.setContent(grid);
        this.getTitle().setText("Talsperren");
    }

    public void createContent(){
        grid.setSizeFull();
        List<Talsperre> sperren = service.getAll();
        grid.setItems(sperren);
        grid.addColumn(Talsperre::captializedName).setHeader("Name");

        grid.addColumn(new ComponentRenderer<>(sperre -> {
            Image image = new Image("/images/"+sperre.getName()+"_small.jpg", sperre.getName());
            image.setMaxHeight("150px");
            image.setMaxWidth("250px");
            return image;
        })).setHeader("Image");

        grid.addColumn(new ComponentRenderer<>(sperre -> {
            Button b = new Button("Details zu " + sperre.captializedName(), buttonClickEvent -> {
                this.getUI().ifPresent(ui -> ui.navigate(TalsperreDetail.class, sperre.getName()));
            });
            return b;
        }));

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }
}