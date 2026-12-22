/*********************************************************************************
 * Copyright © 2026 Janty Azmat. All Rights Reserved.
 * --
 * DISCLAIMER:
 * THIS DISCLAIMER IS NOT A LICENSE AND DOES NOT GRANT ANY RIGHTS OR PERMISSIONS.
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS “AS IS”
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 ********************************************************************************/

package org.eu.azmat.ezlibs.eztableview;

import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.framework.junit5.TestFx;
import org.testfx.util.WaitForAsyncUtils;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.MissingResourceException;

import static org.eu.azmat.ezlibs.eztableview.TestClasses.*;
import static org.testfx.assertions.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
class EzTableViewTestFXTest {
    private static final String CSS_RESOURCE_RED = "red-ez-table-view.css";
    private static final String CSS_RESOURCE_DIF_ROW_HEIGHT = "diff-row-height-ez-table-view.css";
    private static final String BUT_ID = "actionButton";
    private AnchorPane root;

    @Start
    private void start(Stage stage) {
        this.root = new AnchorPane();
        stage.setScene(new Scene(this.root, 800.0, 440.0));
        stage.show();
    }

    private void prepButton(FxRobot robot, EventHandler<ActionEvent> handler) {
        Button button = new Button("Action");
        button.setId(BUT_ID);
        button.setOnAction(handler);
        setAnchors(button, null, 5.0, 10.0, 10.0);
        robot.interact(() -> this.root.getChildren().add(button));
    }

    private String prepResource(String resource) {
        final URL cssRedFile = this.getClass().getResource(resource);
        if (cssRedFile == null) {
            throw new MissingResourceException(
                "Missing '" + resource + "' resource.", this.getClass().getName(), resource);
        }
        return cssRedFile.toExternalForm();
    }

    @TestFx
    void ezTableView_WhenNormalOperationWithNestedColumns_ShouldReflectOnItemsAndColumns(FxRobot robot) {
        EzTableView<FullNameArticle> ezTable = prepTable(FullNameArticle.class, 3, false, null);
        setAnchors(ezTable, 5.0, 50.0, 5.0, 5.0);
        this.prepButton(robot, _ -> ezTable.getItems().add(newOf(FullNameArticle.class)));
        robot.interact(() -> this.root.getChildren().add(ezTable));

        assertThat(this.root).hasExactlyNumChildren(2);
        assertThat(ezTable).hasExactlyNumRows(3)
            .hasTableCell(ezTable.getItems().getFirst().getFirstName())
            .hasTableCell(ezTable.getItems().getLast().getLastName());
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(4)
            .hasTableCell(ezTable.getItems().getLast().getFirstName())
            .hasTableCell(ezTable.getItems().getLast().getLastName());
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(5)
            .hasTableCell(ezTable.getItems().getLast().getFirstName())
            .hasTableCell(ezTable.getItems().getLast().getLastName());
    }

    @TestFx
    void ezTableView_WhenAddingStyleSheet_ShouldNotResetOriginalSheetAndShouldReflectNewColorAndHeight(FxRobot robot) {
        EzTableView<Article> ezTable = new EzTableView<>();

        setAnchors(ezTable,5.0);
        robot.interact(() -> this.root.getChildren().add(ezTable));
        ezTable.getItems().add(newOf(Article.class));
        WaitForAsyncUtils.waitForFxEvents();
        double rowHeightBefore = ((TableRow<?>) robot.lookup(".table-row-cell").query()).getHeight();
        robot.interact(() -> {
            ezTable.getStylesheets().add(prepResource(CSS_RESOURCE_RED));
            WaitForAsyncUtils.waitForFxEvents();
            ezTable.applyCss();
            ezTable.layout();
        });

        assertThat(ezTable.getBackground().getFills().getFirst().getFill()).isEqualTo(Color.RED);
        assertThat(((TableRow<?>) robot.lookup(".table-row-cell").query()).getHeight()).isEqualTo(rowHeightBefore);

        robot.interact(() -> {
            ezTable.getStylesheets().add(prepResource(CSS_RESOURCE_DIF_ROW_HEIGHT));
            WaitForAsyncUtils.waitForFxEvents();
            ezTable.applyCss();
            ezTable.layout();
        });

        assertThat(ezTable.getBackground().getFills().getFirst().getFill()).isEqualTo(Color.RED);
        assertThat(((TableRow<?>) robot.lookup(".table-row-cell").query()).getHeight()).isNotEqualTo(rowHeightBefore);
    }

    @TestFx
    void setGetCellFactories_WhenRegularAndFaulty_ShouldReflectOnItemsColumnsAndThrowProperExceptions(FxRobot robot) {
        ObservableMap<String, Callback<TableColumn<ListedArticle, ?>, TableCell<ListedArticle, ?>>>
            factories = FXCollections.observableMap(HashMap.newHashMap(ListedArticle.class.getDeclaredFields().length));
        factories.put("age",TestClasses::ageCellFactory);
        EzTableView<ListedArticle> ezTable = new EzTableView<>();
        ezTable.setCellFactories(factories);
        this.prepButton(robot, _ -> {
            ezTable.getItems().add(newOf(ListedArticle.class));
            ezTable.scrollTo(ezTable.getColumns().size() - 1);
        });
        setAnchors(ezTable, 5.0, 50.0, 5.0, 5.0);
        robot.interact(() -> this.root.getChildren().add(ezTable));
        ezTable.getItems().addAll(newsOf(ListedArticle.class, 2));

        assertThat(ezTable.getCellFactories()).hasSameHashCodeAs(factories);
        assertThat(ezTable).hasExactlyNumRows(2);
        assertThat(ezTable.getColumns()).hasSize(3);
        assertThatIllegalStateException()
            .isThrownBy(() -> ezTable.setCellFactories(factories))
            .withMessageEndingWith("populated with columns.");
        robot.interact(ezTable.getColumns()::clear);
        assertThat(ezTable).hasExactlyNumRows(2);
        assertThat(ezTable.getColumns()).isEmpty();
        factories.put("children", TestClasses::childrenCellFactory);
        assertThatNoException().isThrownBy(
            () -> ezTable.setCellFactories(FXCollections.observableMap(Map.copyOf(factories)), true));
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(3).hasTableCell(ezTable.getItems().getLast().getName());
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(4).hasTableCell(ezTable.getItems().getLast().getName());
        robot.interact(() -> {
            ezTable.getItems().clear();
            ezTable.getColumns().clear();
        });
        assertThat(ezTable).hasExactlyNumRows(0);
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(1).hasTableCell(ezTable.getItems().getLast().getName());
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(2).hasTableCell(ezTable.getItems().getLast().getName());
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(3).hasTableCell(ezTable.getItems().getLast().getName());
        robot.clickOn("#" + BUT_ID);
        assertThat(ezTable).hasExactlyNumRows(4).hasTableCell(ezTable.getItems().getLast().getName());
    }
}
