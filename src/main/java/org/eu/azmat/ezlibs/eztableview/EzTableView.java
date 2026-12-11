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
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eu.azmat.ezlibs.eztableview.annotation.AnnotationValidators;
import org.eu.azmat.ezlibs.eztableview.annotation.AssignColumn;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * TODO: JavaDoc
 *
 * @param <T>   the type of the objects contained within the EzTableView items list.
 */
public class EzTableView<T> extends TableView<T> {

    private class ItemsChangeListener implements ListChangeListener<T> {
        @Override
        public void onChanged(Change<? extends T> __) {
            if (!EzTableView.this.getItems().isEmpty()) {
                EzTableView.this.getItems().removeListener(this);
                @SuppressWarnings("unchecked")
                Class<T> clazz = (Class<T>) EzTableView.this.getItems().getFirst().getClass();
                EzTableView.this.clazz = clazz;
                EzTableView.this.createColumns();
                EzTableView.this.itemsChangeListener = null;
            }
        }
    }

    private static final String DEF_NO_CONTENT = "No Content To Show";
    private static final String COL_ORDER_KEY = "colOrderKey";
    private Class<T> clazz;
    private boolean onlyUseAnnotatedProps;
    private ItemsChangeListener itemsChangeListener;

    /**
     * TODO: JavaDoc
     */
    public EzTableView() {
        this(false);
    }

    /**
     * TODO: JavaDoc
     *
     * @param onlyUseAnnotatedProps TODO: JavaDoc
     */
    public EzTableView(boolean onlyUseAnnotatedProps) {
        this(FXCollections.observableArrayList(), onlyUseAnnotatedProps);
    }

    /**
     * TODO: JavaDoc
     *
     * @param items                 TODO: JavaDoc
     * @param onlyUseAnnotatedProps TODO: JavaDoc
     */
    public EzTableView(ObservableList<T> items, boolean onlyUseAnnotatedProps) {
        super(items);
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
        this.setPlaceholder(new Label(EzTableView.DEF_NO_CONTENT));
        if (items == null || items.isEmpty()) {
            this.itemsChangeListener = new ItemsChangeListener();
            this.getItems().addListener(this.itemsChangeListener);
        } else {
            @SuppressWarnings("unchecked")
            Class<T> clazz = (Class<T>) items.getFirst().getClass();
            this.clazz = clazz;
            this.createColumns();
        }
    }

    /**
     * TODO: JavaDoc
     *
     * @return  TODO: JavaDoc
     */
    public boolean isOnlyUseAnnotatedProps() {
        return this.onlyUseAnnotatedProps;
    }

    /**
     * TODO: JavaDoc
     *
     * @param onlyUseAnnotatedProps     TODO: JavaDoc
     * @throws IllegalStateException    when invoked while this 'EzTableView' object already has columns.
     */
    public void setOnlyUseAnnotatedProps(boolean onlyUseAnnotatedProps) throws IllegalStateException {
        if (this.onlyUseAnnotatedProps != onlyUseAnnotatedProps && !this.getColumns().isEmpty()) {
            throw new IllegalStateException(
                "Cannot invoke 'setOnlyUseAnnotatedProps' while this 'EzTableView' object already has columns.");
        }
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
        if (this.clazz != null && this.getColumns().isEmpty()) {
            this.createColumns();
        }
    }

    private void createColumns() {
        Stream<Method> methodStream = this.onlyUseAnnotatedProps
            ? Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(AssignColumn.class)
                    && AnnotationValidators.validateAssignColumn(method))
            : this.clazz.isRecord()
            ? Arrays.stream(this.clazz.getRecordComponents()).map(RecordComponent::getAccessor)
            : Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.getDeclaringClass() == this.clazz
                    && Modifier.isPublic(method.getModifiers())
                    && method.getParameterCount() == 0
                    && !method.getReturnType().equals(Void.TYPE));

        methodStream.map(this::createColumn)
            .filter(Predicate.not(this.getColumns()::contains))
            .forEach(this.getColumns()::add);

        Comparator<TableColumn<T, ?>> comparator = Comparator.comparingInt(
            column -> (Integer) column.getProperties().get(EzTableView.COL_ORDER_KEY));
        this.getColumns().sort(comparator);
        this.getColumns().stream()
            .filter(column -> !column.getColumns().isEmpty())
            .forEach(column -> column.getColumns().sort(comparator));
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private TableColumn<T, ?> createColumn(Method method) {
        TableColumn<T, ?> column = new TableColumn<>();
        AssignColumn assignColumn = method.getAnnotation(AssignColumn.class);
        TableColumn<T, ?> parentColumn = assignColumn == null || assignColumn.columnParentHeader().isBlank()
            ? null : this.getColumns().stream()
                .filter(tableColumn -> tableColumn.getText().equals(assignColumn.columnParentHeader()))
                .findAny().orElse(new TableColumn<>(assignColumn.columnParentHeader()));
        String property = method.getDeclaringClass().isRecord()
            ? method.getName()
            : method.getName().startsWith("get") && method.getName().length() > 3
            ? method.getName().replaceFirst("get", "")
            : method.getName().startsWith("is") && method.getName().length() > 2
            ? method.getName().replaceFirst("is", "")
            : method.getName();

        if (assignColumn != null && !assignColumn.columnHeader().isBlank()) {
            column.setText(assignColumn.columnHeader());
        } else {
            column.setText(Character.toUpperCase(property.charAt(0)) + property.substring(1));
        }

        column.setStyle( "-fx-alignment: center;");
        column.getProperties().put(
            EzTableView.COL_ORDER_KEY, assignColumn == null ? AssignColumn.UNORDERED : assignColumn.value());
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        if (parentColumn != null) {
            parentColumn.getColumns().add(column);
            Integer columnIndex = (Integer) column.getProperties().get(EzTableView.COL_ORDER_KEY);
            Integer parentIndex = (Integer) parentColumn.getProperties().get(EzTableView.COL_ORDER_KEY);
            if (parentIndex == null || parentIndex > columnIndex) {
                parentColumn.getProperties().put(EzTableView.COL_ORDER_KEY, columnIndex);
            }
            column = parentColumn;
        }
        return column;
    }
}
