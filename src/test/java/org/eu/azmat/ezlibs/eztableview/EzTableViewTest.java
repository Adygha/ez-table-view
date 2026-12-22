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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import java.util.HashMap;
import java.util.List;

import static org.eu.azmat.ezlibs.eztableview.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
class EzTableViewTest {

    @Test
    void ezTableView_UsingRegularArticle_ShouldReflectOnItemsAndColumns() {
        EzTableView<Article> ezTable = prepTable(Article.class, 1, false, null);

        assertEquals(1, ezTable.getItems().size());
        assertEquals(3, ezTable.getColumns().size());
        assertEquals(1, ezTable.getColumns().stream().filter(column -> column.getText().equals("Name")).count());
        assertEquals(1, ezTable.getColumns().stream().filter(column -> column.getText().equals("Age")).count());
        assertEquals(1, ezTable.getColumns().stream().filter(column -> column.getText().equals("Single")).count());
    }

    @Test
    void ezTableView_UsingRegularRecordArticle_ShouldReflectOnItemsAndColumns() {
        EzTableView<RecordArticle> ezTable = prepTable(RecordArticle.class, 1, false, null);

        assertEquals(1, ezTable.getItems().size());
        assertEquals(3, ezTable.getColumns().size());
        assertEquals(1, ezTable.getColumns().stream().filter(column -> column.getText().equals("Name")).count());
        assertEquals(1, ezTable.getColumns().stream().filter(column -> column.getText().equals("Age")).count());
        assertEquals(1, ezTable.getColumns().stream().filter(column -> column.getText().equals("Single")).count());
    }

    @Test
    void ezTableView_UsingRegularAnnotatedRecordArticle_ShouldReflectOnItemsAndColumnsOrder() {
        EzTableView<AnnotatedRecordArticle> ezTable = prepTable(AnnotatedRecordArticle.class, 1, false, null);

        assertEquals(1, ezTable.getItems().size());
        assertEquals(3, ezTable.getColumns().size());
        assertEquals("Name", ezTable.getColumns().getFirst().getText());
        assertEquals("Single", ezTable.getColumns().get(1).getText());
        assertEquals("Age", ezTable.getColumns().getLast().getText());
    }

    @Test
    void ezTableView_UsingRegularAnnotatedArticle_ShouldReflectOnItemsAndColumnsOrder() {
        EzTableView<AnnotatedArticle> ezTable = prepTable(AnnotatedArticle.class, 1, false, null);

        assertEquals(1, ezTable.getItems().size());
        assertEquals(3, ezTable.getColumns().size());
        assertEquals("Name", ezTable.getColumns().getFirst().getText());
        assertEquals("Single", ezTable.getColumns().get(1).getText());
        assertEquals("Age", ezTable.getColumns().getLast().getText());
    }

    @Test
    void setGetOnlyUseAnnotatedProps_WhenCheckAndChange_ShouldReflectOnColumns() {
        EzTableView<NotFullyAnnotatedRecordArticle> recordEzTable = new EzTableView<>();
        EzTableView<NotFullyAnnotatedArticle> ezTable = new EzTableView<>();

        assertFalse(recordEzTable.isOnlyUseAnnotatedProps());
        recordEzTable.setOnlyUseAnnotatedProps(true);
        assertTrue(recordEzTable.isOnlyUseAnnotatedProps());
        recordEzTable.getItems().add(newOf(NotFullyAnnotatedRecordArticle.class));
        assertEquals(2, recordEzTable.getColumns().size());
        assertEquals("Name", recordEzTable.getColumns().getFirst().getText());
        assertEquals("Age", recordEzTable.getColumns().getLast().getText());

        assertFalse(ezTable.isOnlyUseAnnotatedProps());
        ezTable.setOnlyUseAnnotatedProps(true);
        assertTrue(ezTable.isOnlyUseAnnotatedProps());
        ezTable.getItems().add(newOf(NotFullyAnnotatedArticle.class));
        assertEquals(2, ezTable.getColumns().size());
        assertEquals("Name", ezTable.getColumns().getFirst().getText());
        assertEquals("Single", ezTable.getColumns().getLast().getText());
    }

    @Test
    void setOnlyUseAnnotatedProps_WhenUsedToChangeAfterPopulatingTable_ShouldThrowException() {
        EzTableView<NotFullyAnnotatedArticle> ezTable = prepTable(NotFullyAnnotatedArticle.class, 2, true, null);

        assertEquals(2, ezTable.getItems().size());
        assertEquals(2, ezTable.getColumns().size());
        assertThrowsExactly(IllegalStateException.class, () -> ezTable.setOnlyUseAnnotatedProps(false));
        ezTable.getColumns().clear();
        assertDoesNotThrow(() -> ezTable.setOnlyUseAnnotatedProps(false));
        ezTable.getItems().add(newOf(NotFullyAnnotatedArticle.class));
        assertEquals(3, ezTable.getItems().size());
        assertEquals(3, ezTable.getColumns().size());
    }

    @Test
    void setCellFactories_WhenPopulatedWithColumns_ShouldThrowException() {
        EzTableView<Article> ezTable = prepTable(Article.class, 1, false, null);
        ObservableMap<String, Callback<TableColumn<Article, ?>, TableCell<Article, ?>>>
            factories = FXCollections.observableMap(HashMap.newHashMap(Article.class.getDeclaredFields().length));

        factories.put("age",TestClasses::ageCellFactory);
        assertTrue(
            assertThrowsExactly(IllegalStateException.class, () -> ezTable.setCellFactories(factories))
                .getMessage().endsWith("populated with columns.")
        );
    }

    @Test
    void setCellFactories_WhenForcedOnNeverPopulated_ShouldThrowException() {
        EzTableView<Article> ezTable = new EzTableView<>();
        ObservableMap<String, Callback<TableColumn<Article, ?>, TableCell<Article, ?>>>
            factories = FXCollections.observableMap(HashMap.newHashMap(Article.class.getDeclaredFields().length));

        factories.put("age",TestClasses::ageCellFactory);
        assertTrue(
            assertThrowsExactly(IllegalStateException.class, () -> ezTable.setCellFactories(factories, true))
                .getMessage().endsWith("never populated by items/rows.")
        );
    }

    @Test
    void getLeafColumns_EvenWhenNestedColumnsExist_ShouldReturnOnlyLeafColumnsOrdered() {
        EzTableView<FullNameArticle> ezTable = new EzTableView<>();
        List<TableColumn<FullNameArticle, ?>> leafColumns = ezTable.getLeafColumns();

        assertEquals(0, ezTable.getColumns().size());
        assertEquals(0, leafColumns.size());

        ezTable.getItems().add(newOf(FullNameArticle.class));
        leafColumns = ezTable.getLeafColumns();

        assertEquals(3, ezTable.getColumns().size());
        assertEquals(4, leafColumns.size());
        assertEquals("Full Name", ezTable.getColumns().getFirst().getText());
        assertEquals("First Name", leafColumns.getFirst().getText());
        assertEquals("Last Name", leafColumns.get(1).getText());
        assertEquals("Age", leafColumns.get(2).getText());
        assertEquals("Single", leafColumns.getLast().getText());
    }

    @Test
    void resetColumns_WhenChangesHappenToOldColumns_ShouldResetToNewDefaultColumns() {
        double randomWidth = RAND.nextDouble(30.0, 40.0);
        EzTableView<AnnotatedArticle> ezTable = prepTable(AnnotatedArticle.class, 1, false, null);
        ezTable.getColumns().addFirst(ezTable.getColumns().removeLast());
        ezTable.getColumns().removeLast();
        ezTable.getColumns().getFirst().setPrefWidth(randomWidth);

        assertEquals(2, ezTable.getColumns().size());
        assertEquals("Age", ezTable.getColumns().getFirst().getText());
        assertEquals("Name", ezTable.getColumns().getLast().getText());
        assertEquals(randomWidth, ezTable.getColumns().getFirst().getWidth());

        ezTable.resetColumns();

        assertEquals(3, ezTable.getColumns().size());
        assertEquals("Name", ezTable.getColumns().getFirst().getText());
        assertEquals("Single", ezTable.getColumns().get(1).getText());
        assertEquals("Age", ezTable.getColumns().getLast().getText());
        assertNotEquals(randomWidth, ezTable.getColumns().getFirst().getWidth());
    }
}
