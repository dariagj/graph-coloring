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