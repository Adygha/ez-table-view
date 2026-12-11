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
import org.eu.azmat.ezlibs.eztableview.annotation.AnnotationValidators;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

import java.util.Arrays;

import static org.eu.azmat.ezlibs.eztableview.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
class EzTableViewTest {

    @Test
    void ezTableView_UsingRegularArticle_ShouldReflectOnItemsAndColumns() {
        EzTableView<Article> ezTableView = new EzTableView<>(
            FXCollections.observableArrayList(new Article("Name", 44, true)), false);

        assertEquals(1, ezTableView.getItems().size());
        assertEquals(3, ezTableView.getColumns().size());
        assertEquals(1, ezTableView.getColumns().stream().filter(column -> column.getText().equals("Name")).count());
        assertEquals(1, ezTableView.getColumns().stream().filter(column -> column.getText().equals("Age")).count());
        assertEquals(1, ezTableView.getColumns().stream().filter(column -> column.getText().equals("Single")).count());
    }

    @Test
    void ezTableView_UsingRegularRecordArticle_ShouldReflectOnItemsAndColumns() {
        EzTableView<RecordArticle> ezTableView = new EzTableView<>(
            FXCollections.observableArrayList(new RecordArticle("Name", 33, true)), false);

        assertEquals(1, ezTableView.getItems().size());
        assertEquals(3, ezTableView.getColumns().size());
        assertEquals(1, ezTableView.getColumns().stream().filter(column -> column.getText().equals("Name")).count());
        assertEquals(1, ezTableView.getColumns().stream().filter(column -> column.getText().equals("Age")).count());
        assertEquals(1, ezTableView.getColumns().stream().filter(column -> column.getText().equals("Single")).count());
    }

    @Test
    void ezTableView_UsingRegularAnnotatedRecordArticle_ShouldReflectOnItemsAndColumnsOrder() {
        EzTableView<AnnotatedRecordArticle> ezTableView = new EzTableView<>(
            FXCollections.observableArrayList(new AnnotatedRecordArticle("Name", 33, true)), false);

        assertEquals(1, ezTableView.getItems().size());
        assertEquals(3, ezTableView.getColumns().size());
        assertEquals("Name", ezTableView.getColumns().getFirst().getText());
        assertEquals("Single", ezTableView.getColumns().get(1).getText());
        assertEquals("Age", ezTableView.getColumns().getLast().getText());
    }

    @Test
    void ezTableView_UsingRegularAnnotatedArticle_ShouldReflectOnItemsAndColumnsOrder() {
        EzTableView<AnnotatedArticle> ezTableView = new EzTableView<>(
            FXCollections.observableArrayList(new AnnotatedArticle("Name", 33, true)), false);

        assertEquals(1, ezTableView.getItems().size());
        assertEquals(3, ezTableView.getColumns().size());
        assertEquals("Name", ezTableView.getColumns().getFirst().getText());
        assertEquals("Single", ezTableView.getColumns().get(1).getText());
        assertEquals("Age", ezTableView.getColumns().getLast().getText());
    }

    @Test
    void setGetOnlyUseAnnotatedProps_WhenCheckAndChange_ShouldReflectOnColumns() {
        EzTableView<NotFullyAnnotatedArticle> EzTableView = new EzTableView<>();
        EzTableView<NotFullyAnnotatedRecordArticle> recordEzTableView = new EzTableView<>();

        assertFalse(recordEzTableView.isOnlyUseAnnotatedProps());
        recordEzTableView.setOnlyUseAnnotatedProps(true);
        assertTrue(recordEzTableView.isOnlyUseAnnotatedProps());
        recordEzTableView.getItems().add(new NotFullyAnnotatedRecordArticle("Name", 33, true));
        assertEquals(2, recordEzTableView.getColumns().size());
        assertEquals("Name", recordEzTableView.getColumns().getFirst().getText());
        assertEquals("Age", recordEzTableView.getColumns().getLast().getText());

        assertFalse(EzTableView.isOnlyUseAnnotatedProps());
        EzTableView.setOnlyUseAnnotatedProps(true);
        assertTrue(EzTableView.isOnlyUseAnnotatedProps());
        EzTableView.getItems().add(new NotFullyAnnotatedArticle("Name", 33, true));
        assertEquals(2, EzTableView.getColumns().size());
        assertEquals("Name", EzTableView.getColumns().getFirst().getText());
        assertEquals("Single", EzTableView.getColumns().getLast().getText());
    }

    @Test
    void setOnlyUseAnnotatedProps_WhenUsedToChangeAfterPopulatingTable_ShouldThrowException() {
        EzTableView<NotFullyAnnotatedArticle> ezTableView = new EzTableView<>(
            FXCollections.observableArrayList(new NotFullyAnnotatedArticle("Name", 44, true)), false);

        assertEquals(1, ezTableView.getItems().size());
        assertEquals(3, ezTableView.getColumns().size());
        assertThrowsExactly(IllegalStateException.class, () -> ezTableView.setOnlyUseAnnotatedProps(true));
        ezTableView.getColumns().clear();
        assertDoesNotThrow(() -> ezTableView.setOnlyUseAnnotatedProps(true));
        ezTableView.getItems().add(new NotFullyAnnotatedArticle("Name", 44, true));
        assertEquals(2, ezTableView.getItems().size());
        assertEquals(2, ezTableView.getColumns().size());
    }

    @Test
    void validateAssignColumnAnnotation_WhenProvidedBogusAnnotation_ShouldThrowException() {
        Arrays.stream(BogusAnnotated.class.getDeclaredMethods())
            .forEach(method -> {
                switch (method.getName()) {
                    case "getBogusNoAnnotation", "getBogusProtected", "getBogusDefaultModifier", "getBogusPrivate",
                            "getBogusReturn", "getBogusParam" -> assertThrowsExactly(

                        IllegalStateException.class,
                        () -> AnnotationValidators.validateAssignColumn(method)
                    );
                    case "isSingle", "getAge", "getName" -> assertDoesNotThrow(
                        () -> AnnotationValidators.validateAssignColumn(method)
                    );
                }
            });
    }

    @Test
    void validateAssignColumnAnnotation_WhenNoThrowProvidedBogusAnnotation_ShouldConditionallyFilter() {
        Arrays.stream(BogusAnnotated.class.getDeclaredMethods())
            .forEach(method -> {
                switch (method.getName()) {
                    case "getBogusNoAnnotation", "getBogusProtected", "getBogusDefaultModifier", "getBogusPrivate",
                         "getBogusReturn", "getBogusParam" -> assertFalse(
                             AnnotationValidators.validateAssignColumn(method, false));
                    case "isSingle", "getAge", "getName" -> assertTrue(
                        AnnotationValidators.validateAssignColumn(method, false));
                }
            });
    }
}
