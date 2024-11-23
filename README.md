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
3. Figure out which of the launch options is for your project by changing line ```"args": ["1"]``` to ```"args": ["2"]```. When you do that, at the end of your terminal line you'll have a 2
   Here's a screenshot: ![Screenshot](photo_2024-10-28_14-05-19.jpg)
4. Change ```"name"``` field to ```"Launch App for (Your name)"```, like in the screenshot.
5. Add a line:
   * if you have mac: ```"vmArgs": "--module-path \"${workspaceFolder}/lib/javafx-sdk-17.0.13-mac/lib\" --add-modules javafx.controls,javafx.fxml,javafx.media"```
   * if you have windows: ```"vmArgs": "--module-path \"${workspaceFolder}/lib/javafx-sdk-17.0.13-win/lib\" --add-modules javafx.controls,javafx.fxml,javafx.media"```
6. Enjoy. You can run your App.java file now through.
7. (Optional) If you want to run it through console, write:
    * go to src directory first: ```cd src``` 
    * if you have a mac: ```javac --module-path "../lib/javafx-sdk-17.0.13-mac/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -d ./../bin *.java && java --module-path "../lib/javafx-sdk-17.0.13-mac/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -cp ./../bin App.java```
  
    * if you have windows:
          * first command: ```javac --module-path "../lib/javafx-sdk-17.0.13-win/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -d ./../bin *.java```
         * second command: ```java --module-path "../lib/javafx-sdk-17.0.13-win/lib" --add-modules javafx.media,javafx.controls,javafx.fxml -cp ./../bin App.java```
   (It's two commands, one javac and other java, you can run them separately.)