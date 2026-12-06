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

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.eu.azmat.ezlibs.eztableview.annotation.ColumnOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.framework.junit5.TestFx;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.testfx.assertions.api.Assertions.assertThat;

@ExtendWith(ApplicationExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EzTableViewTest {

//    public record Person(@ColumnOrder(0) String name, @ColumnOrder(1) int age, @ColumnOrder(2) boolean single) {}

    public static class Person {
        private String name;
        private int age;
        private boolean single;

        public Person(String name, int age, boolean single) {
            this.name = name;
            this.age = age;
            this.single = single;
        }

        @ColumnOrder(0)
        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        @ColumnOrder(1)
        public int getAge() {
            return this.age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @ColumnOrder(2)
        public boolean isSingle() {
            return this.single;
        }

        public void setSingle(boolean single) {
            this.single = single;
        }
    }

    private AnchorPane root;
    private EzTableView<Person> ezTableView;
    private Button button;
    private int i;
    private Random random;

    @Start
    private void start(Stage stage) {
        List<Person> data = new ArrayList<>();
        this.random = new Random();
        data.add(new Person("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean()));
        data.add(new Person("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean()));
        data.add(new Person("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean()));
        this.ezTableView = new EzTableView<>(data, null);
        this.button = new Button("Put Table");
        this.root = new AnchorPane(button);

        AnchorPane.setTopAnchor(this.ezTableView, 5.0);
        AnchorPane.setLeftAnchor(this.ezTableView, 5.0);
        AnchorPane.setBottomAnchor(this.ezTableView, 50.0);
        AnchorPane.setRightAnchor(this.ezTableView, 5.0);

        AnchorPane.setLeftAnchor(this.button, 5.0);
        AnchorPane.setBottomAnchor(this.button, 5.0);
        AnchorPane.setRightAnchor(this.button, 5.0);

        this.button.setOnAction(_ -> this.root.getChildren().add(this.ezTableView));
        stage.setScene(new Scene(this.root, 800.0, 440.0));
        stage.show();
    }

    @TestFx
    @Order(1)
    void ezTableView_VariedTest(FxRobot robot) {
        robot.clickOn(this.button);
        assertThat(this.root).hasExactlyNumChildren(2);
        assertThat(this.ezTableView).hasExactlyNumRows(i);
        this.button.setOnAction(_ -> this.ezTableView.getItems().add(
            new Person("Name" + i + " Surname" + i++, random.nextInt(20, 100), random.nextBoolean())));
        robot.clickOn(this.button);
        assertThat(this.ezTableView).hasExactlyNumRows(i);
        robot.clickOn(this.button);
        assertThat(this.ezTableView).hasExactlyNumRows(i);
//        robot.sleep(3000);
    }
}
