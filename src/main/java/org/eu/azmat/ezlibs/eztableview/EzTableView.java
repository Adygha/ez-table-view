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

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.eu.azmat.ezlibs.eztableview.annotation.AnnotationValidators;
import org.eu.azmat.ezlibs.eztableview.annotation.AssignColumn;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class EzTableView<T> extends TableView<T> {
    private static final String DEF_NO_CONTENT = "No Content To Show";
    private static final String COL_ORDER_KEY = "colOrderKey";
    private Class<T> clazz;
    private boolean onlyUseAnnotatedProps;
//    private Map<String, Supplier<Control>> propertyBindings;

    public EzTableView(boolean onlyUseAnnotatedProps) {
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
//        this.propertyBindings = new HashMap<>();

        this.itemsProperty().addListener(( _, _, newValue) -> {
            if (this.clazz == null && newValue != null && !newValue.isEmpty()) {
                @SuppressWarnings("unchecked")
                Class<T> clazz = (Class<T>) newValue.getFirst().getClass();
                this.clazz = clazz;
            }
        });
        this.setPlaceholder(new Label(EzTableView.DEF_NO_CONTENT));
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

//    @SafeVarargs
    public EzTableView(List<T> data, boolean onlyUseAnnotatedProps) { //, EventHandler<InputEvent> editRequestedHandler,
//                       Map.Entry<String, Supplier<Control>>... args) {

        this(onlyUseAnnotatedProps);
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Provided argument 'data' should not be null or empty.");
        }
        @SuppressWarnings("unchecked")
        Class<T> clazz = (Class<T>) data.getFirst().getClass();
        this.clazz = clazz;
//        Arrays.stream(args).forEach(entry -> this.propertyBindings.put(entry.getKey(), entry.getValue()));
//        if (editRequestedHandler != null) {
//            this.setRowFactory(_ -> {
//                TableRow<T> tableRow = new TableRow<>();
//                tableRow.setOnTouchStationary(editRequestedHandler);
//                tableRow.setOnMouseClicked(event -> {
//                    if (event.getClickCount() == 2 && !tableRow.isEmpty()) {
//                        editRequestedHandler.handle(event);
//                    }
//                });
//                return tableRow;
//            });
//        }
        this.createColumns();
        this.getItems().addAll(data);
    }

    public boolean isOnlyUseAnnotatedProps() {
        return this.onlyUseAnnotatedProps;
    }

    public void setOnlyUseAnnotatedProps(boolean onlyUseAnnotatedProps) {
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
    }

    private void createColumns() {
//        if (clazz.isRecord()) {
//            Arrays.stream(clazz.getDeclaredMethods())
//                .filter(
//                    method -> Modifier.isPublic(method.getModifiers())
//                    && method.getParameterCount() == 0
//                    && !method.getName().equals("toString")
//                    && !method.getName().equals("hashCode")
//                )
//                .forEach(method -> this.getColumns().add(this.createColumn(method)));
//        } else {
//            try {
//                Arrays.stream(Introspector.getBeanInfo(clazz, Object.class).getPropertyDescriptors())
//                    .map(PropertyDescriptor::getReadMethod)
//                    .filter(method -> method != null && Modifier.isPublic(method.getModifiers()))
//                    .forEach(method -> this.getColumns().add(this.createColumn(method)));
//            } catch (IntrospectionException _) {
//                this.setPlaceholder(new Label(EzTableView.DEF_NO_CONTENT));
//            }
//        }

        if (this.isOnlyUseAnnotatedProps()) {
            Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(AssignColumn.class))
                .filter(AnnotationValidators::validateAssignColumnAnnotation)
                .map(this::createColumn)
                .forEach(this.getColumns()::add);
        } else if (this.clazz.isRecord()) {
            Arrays.stream(this.clazz.getRecordComponents())
                .forEach(recordComponent -> {
                    var xxx = recordComponent.getAccessor();
                    this.getColumns().add(this.createColumn(xxx));
                });
        } else {
            Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.getDeclaringClass() == this.clazz
                    && Modifier.isPublic(method.getModifiers())
                    && method.getParameterCount() == 0
                    && !method.getReturnType().equals(Void.TYPE))
                .forEach(method -> this.getColumns().add(this.createColumn(method)));
        }
        this.getColumns().sort(Comparator.comparingInt(
            column -> (int) column.getProperties().get(EzTableView.COL_ORDER_KEY)));
    }

    private <X> TableColumn<T, X> createColumn(Method method) {
        TableColumn<T, X> column = new TableColumn<>();
//        column.setCellValueFactory(
//            features -> {
//                try {
//                    @SuppressWarnings("unchecked")
//                    X value = (X) method.invoke(features.getValue());
//                    return new SimpleObjectProperty<>(value);
//                } catch (IllegalAccessException | InvocationTargetException e) {
//                    return null;
//                }
//            }
//        );
        if (method.getDeclaringClass().isRecord()) {
            column.setText(method.getName().substring(0, 1).toUpperCase() + method.getName().substring(1));
        } else if (method.getName().startsWith("get")) {
            column.setText(method.getName().replaceFirst("get", ""));
        } else if (method.getName().startsWith("is")) {
            column.setText(method.getName().replaceFirst("is", ""));
        } else {
            column.setText(method.getName());
        }
        column.setStyle( "-fx-alignment: center;");
        column.getProperties().put(
            EzTableView.COL_ORDER_KEY,
            method.isAnnotationPresent(AssignColumn.class)
                ? method.getAnnotation(AssignColumn.class).value()
                : AssignColumn.UNORDERED
        );
        column.setCellValueFactory(new PropertyValueFactory<>(column.getText().toLowerCase()));
        return column;
    }
}
