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

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;
import org.eu.azmat.ezlibs.eztableview.annotation.AnnotationValidators;
import org.eu.azmat.ezlibs.eztableview.annotation.AssignColumn;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * An easy table view control that is used to auto-create and auto-organize its columns (and its cells when specified)
 * based on the objects/items/beans that are used to populate it.
 *
 * @param <T>   the type of the objects/items/beans that are used to populate the 'EzTableView' items list.
 */
public class EzTableView<T> extends TableView<T> {
    private static final String DEF_NO_CONTENT = "No Content To Show";
    private static final String COL_ORDER_KEY = "colOrderKey";
    private Class<T> clazz;
    private boolean onlyUseAnnotatedProps;
    private ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories;

    /**
     * The default constructor with an empty items list.
     */
    public EzTableView() {
        this(false);
    }

    /**
     * The constructor with an empty items list that specifies if only the '@AssignColumn' annotated object/item/bean
     * properties will be used to create new columns.
     *
     * @param onlyUseAnnotatedProps 'true' to specify that only the '@AssignColumn' annotated object/item/bean
     *                              properties will be used to create new columns. Otherwise, 'false', where all the
     *                              populating object/item/bean properties will be used to auto-create new column.
     */
    public EzTableView(boolean onlyUseAnnotatedProps) {
        this(FXCollections.observableArrayList(), onlyUseAnnotatedProps);
    }

    /**
     * The constructor that specifies the items list for the objects/items/beans that will populate this new table.
     *
     * @param items the items list for the objects/items/beans that will populate this new table.
     */
    public EzTableView(ObservableList<T> items) {
        this(items, false);
    }

    /**
     * The constructor that specifies the items list for the objects/items/beans that will populate this new table, and
     * also specifies if only the '@AssignColumn' annotated object/item/bean properties will be used to create new
     * columns.
     *
     * @param items                 the items list for the objects/items/beans that will populate this new table.
     * @param onlyUseAnnotatedProps 'true' to specify that only the '@AssignColumn' annotated object/item/bean
     *                              properties will be used to create new columns. Otherwise, 'false', where all the
     *                              populating object/item/bean properties will be used to auto-create new column.
     */
    public EzTableView(ObservableList<T> items, boolean onlyUseAnnotatedProps) {
        this(items, onlyUseAnnotatedProps, null);
    }

    /**
     * The more detailed constructor for the new 'EzTableView' object. It specifies the list of objects/beans/items, the
     * option to only use the '@AssignColumn' annotated object/item/bean properties will be used to create new columns,
     * and the cell factories to auto-create cells for the object/item/bean properties.
     *
     * @param items                 the items list for the objects/items/beans that will populate this new table.
     * @param onlyUseAnnotatedProps 'true' to specify that only the '@AssignColumn' annotated object/item/bean
     *                              properties will be used to create new columns. Otherwise, 'false', where all the
     *                              populating object/item/bean properties will be used to auto-create new column.
     * @param cellFactories         an observable map containing the cell factories used to auto-create cells for the
     *                              object/item/bean properties.
     */
    public EzTableView(ObservableList<T> items,
                       boolean onlyUseAnnotatedProps,
                       ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories) {

        super(items);
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
        this.cellFactories = FXCollections.unmodifiableObservableMap(
            cellFactories == null ? FXCollections.emptyObservableMap() : cellFactories);
        this.setPlaceholder(new Label(EzTableView.DEF_NO_CONTENT));
        if (items != null && !items.isEmpty()) {
            @SuppressWarnings("unchecked")
            Class<T> clazz = (Class<T>) items.getFirst().getClass();
            this.clazz = clazz;
            this.createColumns();
        }
        this.getItems().addListener((ListChangeListener.Change<? extends T> _) -> {
            if (this.clazz == null && !this.getItems().isEmpty()) {
                @SuppressWarnings("unchecked")
                Class<T> clazz = (Class<T>) this.getItems().getFirst().getClass();
                this.clazz = clazz;
                this.createColumns();
            } else if (this.getColumns().isEmpty() && this.clazz != null) {
                this.createColumns();
            }
        });
    }

    /**
     * Gets cell factories used to auto-create cells for the object/item/bean properties for this 'EzTableView' object.
     *
     * @return  the cell factories used to auto-create cells for the object/item/bean properties.
     */
    public ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> getCellFactories() {
        return this.cellFactories;
    }

    /**
     * Sets cell factories used to auto-create cells for the object/item/bean properties for this 'EzTableView' object.
     * Cannot use this setter while this 'EzTableView' object is populated with column, or-else 'IllegalStateException'
     * will be thrown.
     *
     * @param cellFactories             an observable map containing the new cell factories used to auto-create cells
     *                                  for the object/item/bean properties for this 'EzTableView' object.
     * @throws IllegalStateException    when setting new cell-factories while this 'EzTableView' object is populated
     *                                  with columns.
     */
    public void setCellFactories(
            ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories)
                throws IllegalStateException {

        this.setCellFactories(cellFactories, false);
    }

    /**
     * Sets cell factories used to auto-create cells for the object/item/bean properties for this 'EzTableView' object,
     * with an option to force creating new column with cells based on the contents of the new cell factories. The
     * 'IllegalStateException' will be thrown when using this setter while this 'EzTableView' object is populated with
     * column. Thw 'IllegalStateException' will also be thrown when 'forceNewColumns' was used (set as 'true') to force
     * column creation if this 'EzTableView' object was never populated by items/rows before.
     *
     * @param cellFactories             an observable map containing the new cell factories used to auto-create cells
     *                                  for the object/item/bean properties.
     * @param forceNewColumns           'true' to force the creation of new column with the newly provided cell
     *                                  factories; otherwise 'false'.
     * @throws IllegalStateException    when setting new cell-factories while this 'EzTableView' object is populated
     *                                  with columns; or when 'forceNewColumns' was used to force column creation if
     *                                  this 'EzTableView' object was never populated by items/rows before.
     */
    public void setCellFactories(
            ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories,
            boolean forceNewColumns) throws IllegalStateException {

        if (!forceNewColumns && !this.getColumns().isEmpty()) {
            throw new IllegalStateException(
                "Cannot set new cell-factories while this EzTableView object is populated with columns.");
        } else if (forceNewColumns && this.clazz == null) {
            throw new IllegalStateException(
                "Cannot force column creation if this EzTableView object was never populated by items/rows.");
        }
        this.cellFactories = FXCollections.unmodifiableObservableMap(cellFactories);
        if (forceNewColumns /* && this.clazz != null */ ) {
            this.createColumns();
        }
    }

    /**
     * Checks the option to only use the '@AssignColumn' annotated object/item/bean properties when creating columns.
     *
     * @return  'true' when the option is set to only use the '@AssignColumn' annotated object/item/bean properties when
     *          creating new columns, or-else 'false'.
     */
    public boolean isOnlyUseAnnotatedProps() {
        return this.onlyUseAnnotatedProps;
    }

    /**
     * Sets the option to only use the '@AssignColumn' annotated object/item/bean properties when creating new columns.
     * The 'IllegalStateException' will be thrown when this setter is invoked while this 'EzTableView' object already
     * has columns.
     *
     * @param onlyUseAnnotatedProps     'true' to set the option to only use the '@AssignColumn' annotated
     *                                  object/item/bean properties when creating new columns, or-else 'false'.
     * @throws IllegalStateException    when invoked while this 'EzTableView' object already has columns.
     */
    public void setOnlyUseAnnotatedProps(boolean onlyUseAnnotatedProps) throws IllegalStateException {
        if (this.onlyUseAnnotatedProps != onlyUseAnnotatedProps && !this.getColumns().isEmpty()) {
            throw new IllegalStateException(
                "Cannot invoke 'setOnlyUseAnnotatedProps' while this 'EzTableView' object already has columns.");
        }
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
    }

    private void createColumns() {
        var policy = this.getColumnResizePolicy();
        this.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        List<Method> methods = this.onlyUseAnnotatedProps
            ? Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(AssignColumn.class)
                    && AnnotationValidators.validateAssignColumn(method)).toList()
            : this.clazz.isRecord()
            ? Arrays.stream(this.clazz.getRecordComponents()).map(RecordComponent::getAccessor).toList()
            : Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.getDeclaringClass() == this.clazz
                    && Modifier.isPublic(method.getModifiers())
                    && method.getParameterCount() == 0
                    && !method.getReturnType().equals(Void.TYPE))
                .toList();
        final double width = (
            (this.getWidth() - this.getInsets().getLeft() - this.getInsets().getRight()) / methods.size()) - 1.0;
        methods.stream()
            .map(method -> this.createColumn(method, width))
//            .filter(Predicate.not(this.getColumns()::contains))
            .distinct()
            .forEach(this.getColumns()::add);
        Comparator<TableColumn<T, ?>> comparator = Comparator.comparingInt(
            column -> (Integer) column.getProperties().get(EzTableView.COL_ORDER_KEY));
        this.getColumns().sort(comparator);
        this.getColumns().stream()
            .filter(column -> !column.getColumns().isEmpty())
            .forEach(column -> column.getColumns().sort(comparator));
        Platform.runLater(() -> {
            this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            this.setColumnResizePolicy(policy);
        });
    }

    private TableColumn<T, Object> createColumn(Method method, double width) {
        TableColumn<T, Object> column = new TableColumn<>();
        AssignColumn assignColumn = method.getAnnotation(AssignColumn.class);
        TableColumn<T, ?> parentColumn = assignColumn == null || assignColumn.columnParentHeader().isBlank()
            ? null : this.getColumns().stream()
                .filter(tableColumn -> tableColumn.getText().equals(assignColumn.columnParentHeader()))
                .findAny().orElse(new TableColumn<>(assignColumn.columnParentHeader()));
        StringBuilder propertyBuild = new StringBuilder(method.getDeclaringClass().isRecord()
            ? method.getName()
            : method.getName().startsWith("get") && method.getName().length() > 3
            ? method.getName().replaceFirst("get", "")
            : method.getName().startsWith("is") && method.getName().length() > 2
            ? method.getName().replaceFirst("is", "")
            : method.getName());
        propertyBuild.setCharAt(0, Character.toLowerCase(propertyBuild.charAt(0)));
        if (assignColumn != null && !assignColumn.columnHeader().isBlank()) {
            column.setText(assignColumn.columnHeader());
        } else {
            column.setText(Character.toUpperCase(propertyBuild.charAt(0)) + propertyBuild.substring(1));
        }
        column.setStyle( "-fx-alignment: center;");
        column.getProperties().put(
            EzTableView.COL_ORDER_KEY, assignColumn == null ? AssignColumn.UNORDERED : assignColumn.value());
        final String property = propertyBuild.toString();
        column.setCellValueFactory(features -> {
            try {
                return new SimpleObjectProperty<>(
                    features.getValue(), property, method.invoke(features.getValue()));
            } catch (IllegalAccessException | InvocationTargetException e) {
                return new SimpleObjectProperty<>(features.getValue(), property, null);
            }
        });
        if (this.cellFactories != null && this.cellFactories.containsKey(property)) {
            column.setCellFactory(this.cellFactories.get(property));
        }
        column.setPrefWidth(width);
        if (parentColumn != null) {
            parentColumn.getColumns().add(column);
            Integer columnIndex = (Integer) column.getProperties().get(EzTableView.COL_ORDER_KEY);
            Integer parentIndex = (Integer) parentColumn.getProperties().get(EzTableView.COL_ORDER_KEY);
            if (parentIndex == null || parentIndex > columnIndex) {
                parentColumn.getProperties().put(EzTableView.COL_ORDER_KEY, columnIndex);
            }
            parentColumn.setPrefWidth(width * parentColumn.getColumns().size());
            @SuppressWarnings("unchecked")
            TableColumn<T, Object> suppressWarningColumn = (TableColumn<T, Object>) parentColumn;
            column = suppressWarningColumn;
        }
        return column;
    }
}
