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
import java.util.Arrays;
import java.util.Comparator;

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
                EzTableView.this.listener = null;
            }
        }
    }

    private static final String DEF_NO_CONTENT = "No Content To Show";
    private static final String COL_ORDER_KEY = "colOrderKey";
    private Class<T> clazz;
    private boolean onlyUseAnnotatedProps;
    private ItemsChangeListener listener;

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
            this.listener = new ItemsChangeListener();
            this.getItems().addListener(this.listener);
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
     * @param onlyUseAnnotatedProps TODO: JavaDoc
     */
    public void setOnlyUseAnnotatedProps(boolean onlyUseAnnotatedProps) {
        this.onlyUseAnnotatedProps = onlyUseAnnotatedProps;
    }

    private void createColumns() {
        if (this.onlyUseAnnotatedProps) {
            Arrays.stream(this.clazz.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(AssignColumn.class))
                .filter(AnnotationValidators::validateAssignColumn)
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
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private <X> TableColumn<T, X> createColumn(Method method) {
        TableColumn<T, X> column = new TableColumn<>();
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
