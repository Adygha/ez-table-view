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
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * TODO: JavaDoc
 *
 * @param <T>   the type of the objects contained within the EzTableView items list.
 */
public class EzTableView<T> extends TableView<T> {
    private static final String DEF_NO_CONTENT = "No Content To Show";
    private static final String COL_ORDER_KEY = "colOrderKey";
    private Class<T> clazz;
    private boolean onlyUseAnnotatedProps;
    private ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories;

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
     * @param items TODO: JavaDoc
     */
    public EzTableView(ObservableList<T> items) {
        this(items, false);
    }

    /**
     * TODO: JavaDoc
     *
     * @param items                 TODO: JavaDoc
     * @param onlyUseAnnotatedProps TODO: JavaDoc
     */
    public EzTableView(ObservableList<T> items, boolean onlyUseAnnotatedProps) {
        this(items, onlyUseAnnotatedProps, null);
    }

    /**
     * TODO: JavaDoc
     *
     * @param items                 TODO: JavaDoc
     * @param onlyUseAnnotatedProps TODO: JavaDoc
     * @param cellFactories         TODO: JavaDoc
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
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    /**
     * TODO: JavaDoc
     *
     * @return  TODO: JavaDoc
     */
    public ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> getCellFactories() {
        return this.cellFactories;
    }

    /**
     * TODO: JavaDoc
     *
     * @param cellFactories             TODO: JavaDoc
     * @throws IllegalStateException    when setting new cell-factories while this 'EzTableView' object is populated
     *                                  with columns.
     */
    public void setCellFactories(
            ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories)
                throws IllegalStateException {

        this.setCellFactories(cellFactories, false);
    }

    /**
     * TODO: JavaDoc
     *
     * @param cellFactories             TODO: JavaDoc
     * @param forceNewColumns           TODO: JavaDoc
     * @throws IllegalStateException    when setting new cell-factories while this 'EzTableView' object is populated
     *                                  with columns; or when 'forceNewColumns' was used to force column creation if
     *                                  this 'EzTableView' object was never populated by elemnts/rows before.
     */
    public void setCellFactories(
            ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> cellFactories,
            boolean forceNewColumns) throws IllegalStateException {

        if (!forceNewColumns && !this.getColumns().isEmpty()) {
            throw new IllegalStateException(
                "Cannot set new cell-factories while this EzTableView object is populated with columns.");
        } else if (forceNewColumns && this.clazz == null) {
            throw new IllegalStateException(
                "Cannot force column creation if this EzTableView object was never populated by elemnts/rows.");
        }
        this.cellFactories = FXCollections.unmodifiableObservableMap(cellFactories);
        if (forceNewColumns /* && this.clazz != null */ ) {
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
        double prefWidth = this.getWidth() / this.getColumns().size();
        this.getColumns().stream()
            .filter(column -> {
                column.setPrefWidth(prefWidth);
                return !column.getColumns().isEmpty();
            })
            .forEach(column -> column.getColumns().sort(comparator));
    }

    private TableColumn<T, Object> createColumn(Method method) {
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
        if (parentColumn != null) {
            parentColumn.getColumns().add(column);
            Integer columnIndex = (Integer) column.getProperties().get(EzTableView.COL_ORDER_KEY);
            Integer parentIndex = (Integer) parentColumn.getProperties().get(EzTableView.COL_ORDER_KEY);
            if (parentIndex == null || parentIndex > columnIndex) {
                parentColumn.getProperties().put(EzTableView.COL_ORDER_KEY, columnIndex);
            }
            @SuppressWarnings("unchecked")
            TableColumn<T, Object> suppressWarningColumn = (TableColumn<T, Object>) parentColumn;
            column = suppressWarningColumn;
        }
        return column;
    }
}
