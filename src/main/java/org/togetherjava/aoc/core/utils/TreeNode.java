package org.togetherjava.aoc.core.utils;

import lombok.Getter;

import java.util.*;

public class TreeNode<T> {
    private T data;
    @Getter private TreeNode<T> parent;
    @Getter private final List<TreeNode<T>> children = new ArrayList<>();

    public TreeNode(T value) {
        data = value;
    }

    public T get() {
        return data;
    }
    public void set(T data) {
        this.data = data;
    }

    public void addChild(TreeNode<T> child) throws IllegalArgumentException {
        if (allValues().contains(child.get())) throw new IllegalArgumentException("Tree cannot contain duplicates.");
        child.parent = this;
        children.add(child);
    }
    public void removeChild(TreeNode<T> child) {
        child.parent = null;
        children.remove(child);
    }

    public boolean isChildOf(T comparing) {
        TreeNode<T> parent = getParent();
        while (parent != null) {
            if (comparing.equals(parent.get())) return true;
            parent = parent.getParent();
        }
        return false;
    }

    public boolean isLeaf() {
        return children.isEmpty();
    }
    public boolean isRoot() {
        return getParent() == null;
    }

    public TreeNode<T> getRoot() {
        return isRoot() ? this : parent.getRoot();
    }

    public Set<T> allValues() {
        Set<T> set = new HashSet<>();

        Queue<TreeNode<T>> queue = new ArrayDeque<>();
        queue.add(getRoot());

        while (!queue.isEmpty()) {
            TreeNode<T> current = queue.poll();
            set.add(current.get());
            if (!current.isLeaf()) {
                queue.addAll(current.getChildren());
            }
        }

        return set;
    }

    public Set<TreeNode<T>> getLeaves() {
        Set<TreeNode<T>> set = new HashSet<>();

        Queue<TreeNode<T>> queue = new ArrayDeque<>();
        queue.add(getRoot());

        while (!queue.isEmpty()) {
            TreeNode<T> current = queue.poll();
            if (current.isLeaf()) {
                set.add(current);
            } else {
                queue.addAll(current.getChildren());
            }
        }

        return set;
    }

    public TreeNode<T> getLeaf(T data) {
        for (TreeNode<T> child : getLeaves()) {
            if (child.get().equals(data)) return child;
        }
        throw new IllegalArgumentException("No such leaf.");
    }

    public List<List<TreeNode<T>>> getLayers() {
        List<List<TreeNode<T>>> layers = new ArrayList<>();
        layers.add(List.of(getRoot()));

        for (int i = 0;; i++) {
            if (layers.get(i).stream().allMatch(TreeNode::isLeaf)) break;
            layers.add(layers.get(i).stream().flatMap(e -> e.getChildren().stream()).toList());
        }

        return layers;
    }

    public List<TreeNode<T>> shortestBranch() {
        TreeNode<T> end;

        Queue<TreeNode<T>> queue = new ArrayDeque<>();
        queue.add(this);

        while (true) {
            TreeNode<T> current = queue.remove();
            if (current.isLeaf()) {
                end = current;
                break;
            }
            queue.addAll(current.getChildren());
        }

        List<TreeNode<T>> path = new ArrayList<>();
        TreeNode<T> current = end;
        while (!current.isRoot()) {
            path.add(current);
            current = current.getParent();
        }

        return path;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        TreeNode<?> treeNode = (TreeNode<?>) o;
        return Objects.equals(data, treeNode.data);
    }

    @Override
    public String toString() {
        return String.format("""
                Value: %s
                Parent: %s
                Children: %s
                """,
                get() != null ? get().toString(): "null",
                !isRoot() ? getParent().get().toString() : "null",
                !isLeaf() ? getChildren().stream().map(n -> n.get().toString()).toList() : "null");
    }
}
