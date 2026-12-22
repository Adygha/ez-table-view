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
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.WeakInvalidationListener;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.scene.control.ScrollBar;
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
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.stream.Stream;

/**
 * An easy table view control that is used to auto-create and auto-organize its columns (and its cells when specified)
 * based on the objects/items/beans that are used to populate it.
 *
 * @param <T>   the type of the objects/items/beans that are used to populate the 'EzTableView' items list.
 */
public class EzTableView<T> extends TableView<T> implements InvalidationListener {
    private static final String CSS_RESOURCE = "ez-table-view.css";
    private static final String CSS_CLASS = "ez-table-view";
    private static final double DEF_MIN_WIDTH = 200.0;
    private static final double DEF_SCROLLBAR_WIDTH = 20.0;
    private static final String KEY_COL_ORDER = "keyColOrder";
    private static final String KEY_COL_WIDTH_RATIO = "keyWidthRatio";
    private static final Comparator<TableColumn<?, ?>> COLUMN_COMPARATOR = Comparator.comparingInt(column -> {
        Integer order = (Integer) column.getProperties().get(EzTableView.KEY_COL_ORDER);
        return order == null ? AssignColumn.UNORDERED : order;
    });
    private Class<T> clazz;
    private boolean onlyUseAnnotatedProps;
    private ObservableMap<String, Callback<TableColumn<T, ?>, TableCell<T, ?>>> cellFactories;
    private Map<String, TableColumn<T, ?>> leafColumns;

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
                       ObservableMap<String, Callback<TableColumn<T, ?>, TableCell<T, ?>>> cellFactories) {

        super(items);
        Platform.runLater(() -> this.setMinWidth(EzTableView.DEF_MIN_WIDTH));
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
        this.cellFactories = FXCollections.unmodifiableObservableMap(
            cellFactories == null ? FXCollections.emptyObservableMap() : cellFactories);
        URL cssFile = this.getClass().getResource(EzTableView.CSS_RESOURCE);
        if (cssFile == null) {
            throw new MissingResourceException("Missing '" + EzTableView.CSS_RESOURCE + "' resource.",
                this.getClass().getName(), EzTableView.CSS_RESOURCE);
        }
        this.getStyleClass().add(EzTableView.CSS_CLASS);
        this.getStylesheets().add(cssFile.toExternalForm());
        if (items != null && !items.isEmpty()) {
            @SuppressWarnings("unchecked")
            Class<T> clazz = (Class<T>) items.getFirst().getClass();
            this.clazz = clazz;
            this.createColumns();
        }
        this.getItems().addListener(new WeakInvalidationListener(this));
        this.parentProperty().addListener(new WeakInvalidationListener(this));
    }

    @Override
    public void invalidated(Observable observable) {
        if (observable instanceof ObservableList<?> tableItems) {
            if (this.clazz == null && !tableItems.isEmpty()) {
                @SuppressWarnings("unchecked")
                Class<T> clazz = (Class<T>) tableItems.getFirst().getClass();
                this.clazz = clazz;
                this.createColumns();
            } else if (this.getColumns().isEmpty() && this.clazz != null) {
                this.createColumns();
            }
        }
    }

    /**
     * Gets cell factories used to auto-create cells for the object/item/bean properties for this 'EzTableView' object.
     *
     * @return  the cell factories used to auto-create cells for the object/item/bean properties.
     */
    public ObservableMap<String, Callback<TableColumn<T, ?>, TableCell<T, ?>>> getCellFactories() {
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
            ObservableMap<String, Callback<TableColumn<T, ?>, TableCell<T, ?>>> cellFactories)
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
     * @throws IllegalStateException    when setting new cell-factories while 'forceNewColumns' is set to 'false' and
     *                                  this 'EzTableView' object is populated with columns; or when 'forceNewColumns'
     *                                  was used to force column creation if this 'EzTableView' object was never
     *                                  populated by items/rows before.
     */
    public void setCellFactories(
            ObservableMap<String, Callback<TableColumn<T, ?>, TableCell<T, ?>>> cellFactories,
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

    /**
     * Gets an unmodifiable sorted (if propper order specified by '@AssignColumn' annotation) list of all leaf columns
     * currently in this 'EzTableView' object. This list will not update if there was a new change in this 'EzTableView'
     * object's columns.
     *
     * @return  an unmodifiable sorted list of all leaf columns in this 'EzTableView' object.
     */
    public List<TableColumn<T, ?>> getLeafColumns() {
        return this.leafColumns == null || this.leafColumns.isEmpty()
            ? Collections.emptyList()
            : this.leafColumns.values().stream().sorted(EzTableView.COLUMN_COMPARATOR).toList();
    }

    /**
     * Resets all the columns in this 'EzTableView' object by clearing all old ones and re-creating new ones.
     */
    public void resetColumns() {
        this.getColumns().clear();
        this.createColumns();
    }

    private void createColumns() {
        List<Method> methods = this.getAccessorMethods();
        methods.forEach(this::createColumn);
        this.getColumns().sort(EzTableView.COLUMN_COMPARATOR);
        this.getColumns().stream()
            .filter(column -> !column.getColumns().isEmpty())
            .forEach(column -> column.getColumns().sort(EzTableView.COLUMN_COMPARATOR));
    }

    private <X> void createColumn(Method method) {
        TableColumn<T, X> column = new TableColumn<>();
        AssignColumn annotation = AnnotationValidators.validateAssignColumnAndExtract(method);
        StringBuilder propertyBuild = new StringBuilder(method.getDeclaringClass().isRecord()
            ? method.getName()
            : method.getName().startsWith("get") && method.getName().length() > 3
            ? method.getName().replaceFirst("get", "")
            : method.getName().startsWith("is") && method.getName().length() > 2
            ? method.getName().replaceFirst("is", "")
            : method.getName());
        propertyBuild.setCharAt(0, Character.toLowerCase(propertyBuild.charAt(0)));
        if (annotation == null || annotation.columnHeader().isBlank()) {
            column.setText(Character.toUpperCase(propertyBuild.charAt(0))
                + propertyBuild.substring(1).replaceAll("(\\p{Ll})(\\p{Lu})", "$1 $2"));
        } else {
            column.setText(annotation.columnHeader());
        }
        column.getProperties().put(
            EzTableView.KEY_COL_ORDER, annotation == null ? AssignColumn.UNORDERED : annotation.value());
        final String property = propertyBuild.toString();
        column.setCellValueFactory(features -> {
            try {
                @SuppressWarnings("unchecked")
                SimpleObjectProperty<X> objectProperty = new SimpleObjectProperty<>(
                    features.getValue(), property, (X) method.invoke(features.getValue()));
                return objectProperty;
            } catch (IllegalAccessException | InvocationTargetException e) {
                return new SimpleObjectProperty<>(features.getValue(), property, null);
            }
        });
        if (this.cellFactories != null && this.cellFactories.containsKey(property)) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Callback<TableColumn<T, X>, TableCell<T, X>> callback = (Callback) this.cellFactories.get(property);
            column.setCellFactory(callback);
        }
        if (annotation != null && annotation.columnWidthRatio() != 0.0) {
            column.getProperties().put(EzTableView.KEY_COL_WIDTH_RATIO, annotation.columnWidthRatio());
            if (annotation.columnWidthRatio() < 0.0) {
                column.setPrefWidth(Math.abs(annotation.columnWidthRatio()));
            } else {
                column.setPrefWidth(this.getCleanWidth() * annotation.columnWidthRatio());
            }
        } else {
            column.setPrefWidth(this.getCleanWidth() / this.leafColumns.size());
        }
        this.leafColumns.put(method.getName(), column);
        this.groupOrAddColumn(column, annotation);
    }

    private void groupOrAddColumn(TableColumn<T, ?> column, AssignColumn annotation) {
        if (annotation == null || annotation.columnParentHeader().isBlank()) {
            this.getColumns().add(column);
        } else {
            TableColumn<T, ?> parent = this.getColumns().stream()
                .filter(col -> col.getText().equals(annotation.columnParentHeader()))
                .peek(parentCol -> {
                    parentCol.getColumns().add(column);
                    parentCol.setPrefWidth(parentCol.getPrefWidth() + column.getPrefWidth());
                })
                .findAny()
                .orElseGet(() -> {
                    TableColumn<T, ?> newParent = new TableColumn<>(annotation.columnParentHeader());
                    newParent.getColumns().add(column);
                    newParent.setPrefWidth(column.getPrefWidth());
                    this.getColumns().add(newParent);
                    return newParent;
                });
            Integer columnOrder = (Integer) column.getProperties().get(EzTableView.KEY_COL_ORDER);
            Integer parentOrder = (Integer) parent.getProperties().get(EzTableView.KEY_COL_ORDER);
            if (parentOrder == null || parentOrder > columnOrder) {
                parent.getProperties().put(EzTableView.KEY_COL_ORDER, columnOrder);
            }
        }
    }

    private List<Method> getAccessorMethods() {
        Stream<Method> methodStream = this.onlyUseAnnotatedProps
            ? Arrays.stream(this.clazz.getDeclaredMethods()).filter(AnnotationValidators::validateAssignColumn)
            : this.clazz.isRecord()
            ? Arrays.stream(this.clazz.getRecordComponents()).map(RecordComponent::getAccessor)
            : Arrays.stream(this.clazz.getDeclaredMethods())
            .filter(method -> method.getDeclaringClass() == this.clazz
                && Modifier.isPublic(method.getModifiers())
                && method.getParameterCount() == 0
                && !method.getReturnType().equals(Void.TYPE));
        List<Method> methods = methodStream.toList();
        if (this.leafColumns == null) {
            this.leafColumns = HashMap.newHashMap(methods.size());
        } else {
            this.leafColumns.clear();
        }
        methods.forEach(method -> this.leafColumns.put(method.getName(), null));
        return methods;
    }

    private double getCleanWidth() {
        ScrollBar scrollbar = (ScrollBar) this.lookup(".scroll-bar");
        return (Math.max(this.getWidth(), EzTableView.DEF_MIN_WIDTH))
            - this.getInsets().getLeft()
            - this.getInsets().getRight()
            - (scrollbar == null ? EzTableView.DEF_SCROLLBAR_WIDTH : scrollbar.getWidth());
    }
}
