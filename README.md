
# Project 1-1, Group 16

First commit. Here goes the explanation of the project for ourselves and for the examiners.

Configure your Git identity locally to use it only for this project:

```
git config --local user.name "(your name)"
git config --local user.email "(your email)"
```

You only have to do it once.
Then do

```
git clone https://gitlab.maastrichtuniversity.nl/bcs1_group16_2024/graph-coloring.git
cd graph-coloring
git remote add origin https://gitlab.maastrichtuniversity.nl/bcs1_group16_2024/graph-coloring.git
git checkout main
```


### Adding changes: 
```
git add .
git commit -m "Here's a list of changes"
git push -u origin main 
```

### To run the project:
```
cd src
javac ReadGraph.java
java ReadGraph.java some/path/to/the/graph.txt
```


# To run App.java:
1. Open .vscode/launch.json
2. Find all configuration options that have line ```"mainClass": "App"```
3. Change ```"name"``` field to ```"Launch App for (Your name)"```, like in the screenshot.
4. Add a line:
   * if you have mac: ```"vmArgs": "--module-path \"${workspaceFolder}/lib/javafx-sdk-17.0.13-mac/lib\" --add-modules javafx.controls,javafx.fxml,javafx.media"```
   * if you have windows: ```"vmArgs": "--module-path \"${workspaceFolder}/lib/javafx-sdk-17.0.13-win/lib\" --add-modules javafx.controls,javafx.fxml,javafx.media"```
5. Enjoy. You can run your App.java file now through.
6. (Optional) If you want to run it through console, write:
    * go to src directory first: ```cd src``` 
    
    * if you have a mac: ```javac --module-path "../lib/javafx-sdk-17.0.13-mac/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -d ./../bin $(find . -name "*.java") && java --module-path "../lib/javafx-sdk-17.0.13-mac/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -cp ./../bin  ./app/App.java```
  
    *  if you have windows:
        * one command: ```javac --module-path "../lib/javafx-sdk-17.0.13-win/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -d ./../bin *.java; & java --module-path "../lib/javafx-sdk-17.0.13-win/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -cp ./../bin App.java```
        * two commands, if you want to run them seperately, first javac and then java: 
            * first command: ```javac --module-path "../lib/javafx-sdk-17.0.13-win/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -d ./../bin *.java```
            * second command: ```java --module-path "../lib/javafx-sdk-17.0.13-win/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -cp ./../bin App.java```


# General structure of the project:
- The project is organized in src directory that separates the application logic, graph related code, resources needed for project and UI components. 
- Inside **app** folder, you’ll find *App.java*, the main JavaFX entry point for launching the application. 
- The **graph** package contains classes like *(Graph.java, ReadGraph.java, Node.java, etc.)* focused on graph logic: desciibing what is a graph, reading graph data, describing nodes and edges, as well as various algorithms for calculating the chromatic number.
- The **ui** folder is further segmented into subdirectories such as **/components**, which have all components inside, including a separate folder for buttons called */buttons*, then **/scenes** for every scene, like the *Kingdom.java, Game.java, FileSelection.java* or the most important *Scenes.java* which creates general layout and base for every other scene in the game.
- Then **util** where utility classes handle common tasks used in multiple files like sound playback, game restarts, timing or loading resources.
- The **resources** folder holds non-code assets: fonts, images, sound files and CSS styles, ensuring a clear separation of design-related elements from source code. 
- Finally, external libraries or compiled classes reside outside src in directories such as **bin** or **lib**.