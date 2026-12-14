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
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.AnchorPane;
import javafx.util.Callback;
import org.eu.azmat.ezlibs.eztableview.annotation.AssignColumn;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

@SuppressWarnings("unused")
public final class TestClasses {
    public static final Random RAND = new Random();

    private TestClasses() {}

    public static <T> T newOf(Class<T> of) {

        try {
            return of.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | NoSuchMethodException
                 | InvocationTargetException | IllegalAccessException e) {

            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] newsOf(Class<T> of, final int count) {
        return (T[]) Stream.generate(() -> {
            try {
                return of.getDeclaredConstructor().newInstance();
            } catch (InstantiationException | NoSuchMethodException
                     | InvocationTargetException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }).limit(count).toArray();
    }

    public static <T> EzTableView<T> prepTable(
        Class<T> clazz,
        int count,
        boolean onlyUseAnnotatedProps,
        ObservableMap<String, Callback<TableColumn<T, Object>, TableCell<T, Object>>> factories) {

        return new EzTableView<>(
            FXCollections.observableArrayList(newsOf(clazz, count)), onlyUseAnnotatedProps, factories);
    }

    public static void setAnchors(Node node, Double topOffset, Double bottomOffset, Double leftOffset, Double rightOffset) {
        AnchorPane.setTopAnchor(node, topOffset);
        AnchorPane.setBottomAnchor(node, bottomOffset);
        AnchorPane.setLeftAnchor(node, leftOffset);
        AnchorPane.setRightAnchor(node, rightOffset);
    }

    public record RecordArticle(String name, int age, boolean single) {
        public RecordArticle() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100), RAND.nextBoolean());
        }
    }

    public record AnnotatedRecordArticle(
        @AssignColumn(0) String name, @AssignColumn(2) int age, @AssignColumn(1) boolean single) {

        public AnnotatedRecordArticle() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100), RAND.nextBoolean());
        }
    }

    public record NotFullyAnnotatedRecordArticle(
        @AssignColumn(0) String name, @AssignColumn(1) int age, boolean single) {

        public NotFullyAnnotatedRecordArticle() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100), RAND.nextBoolean());
        }
    }

    public static class Article {
        private String name;
        private int age;
        private boolean single;

        public Article(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        public Article() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100), RAND.nextBoolean());
        }

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    public static class AnnotatedArticle {
        private String name;
        private int age;
        private boolean single;

        public AnnotatedArticle(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        public AnnotatedArticle() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100), RAND.nextBoolean());
        }

        @AssignColumn(0)
        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @AssignColumn(2)
        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(1)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    public static class NotFullyAnnotatedArticle {
        private String name;
        private int age;
        private boolean single;

        public NotFullyAnnotatedArticle(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        public NotFullyAnnotatedArticle() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100), RAND.nextBoolean());
        }

        @AssignColumn(0)
        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(1)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    public static class FullNameArticle {
        private String firstName;
        private String lastName;
        private int age;
        private boolean single;

        public FullNameArticle(String firstName, String lastName, int age, boolean single) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
            this.single = single;
        }

        public FullNameArticle() {
            this("FirstName" + RAND.nextInt(Integer.MAX_VALUE), "LastName" + RAND.nextInt(Integer.MAX_VALUE),
                RAND.nextInt(20, 100), RAND.nextBoolean());
        }

        @AssignColumn(value = 0, columnParentHeader = "Full Name")
        public String getFirstName() {
            return this.firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        @AssignColumn(value = 1, columnParentHeader = "Full Name")
        public String getLastName() {
            return this.lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        @AssignColumn(2)
        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(3)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    public static class BogusAnnotated {

        @AssignColumn(0)
        public String getName() {
            return "Name";
        }

        @AssignColumn(1)
        public int getAge() {
            return 33;
        }

        @AssignColumn
        public boolean isSingle() {
            return true;
        }

        @AssignColumn
        public boolean getBogusParam(boolean isBogus) {
            return isBogus;
        }

        @AssignColumn(2)
        public void getBogusReturn() {
            IO.println("Should Not Pass.");
        }

        @AssignColumn(1)
        private int getBogusPrivate() {
            return 44;
        }

        @AssignColumn(1)
        int getBogusDefaultModifier() {
            return 55;
        }

        @AssignColumn(1)
        protected int getBogusProtected() {
            return 66;
        }

        public boolean getBogusNoAnnotation() {
            return true;
        }
    }

    public static class NestedArticle {
        private String name;
        private int age;
        private final List<RecordArticle> children;

        public NestedArticle(String name, int age, List<RecordArticle> children) {
            this.name = name;
            this.age = age;
            this.children = children;
        }

        public NestedArticle() {
            this("Name" + RAND.nextInt(Integer.MAX_VALUE), RAND.nextInt(20, 100),
                List.of(newOf(RecordArticle.class), newOf(RecordArticle.class), newOf(RecordArticle.class)));
        }

        @AssignColumn(0)
        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @AssignColumn(1)
        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @AssignColumn(2)
        public List<RecordArticle> getChildren() {
            return this.children;
        }
    }

    public static <T> TableCell<T, Object> ageCellFactory(TableColumn<T, Object> column) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                this.setText(null);
                if (empty) {
                    this.setGraphic(null);
                } else {
                    CheckBox checkBox = new CheckBox();
                    checkBox.setDisable(true);
                    this.setGraphic(checkBox);
                }
            }
        };
    }

    public static <T> TableCell<T, Object> childrenCellFactory(TableColumn<T, Object> column) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                this.setText(null);
                if (empty) {
                    this.setGraphic(null);
                } else {
                    @SuppressWarnings("unchecked")
                    EzTableView<RecordArticle> insideTable = new EzTableView<>(
                        FXCollections.observableList((List<RecordArticle>) item));
                    insideTable.setMinHeight(110.0);
                    insideTable.setPrefHeight(110.0);
                    insideTable.setMaxHeight(200.0);
                    this.setGraphic(insideTable);
                }
            }
        };
    }
}
