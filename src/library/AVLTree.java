package library;

import java.util.ArrayList;
import java.util.List;

public class AVLTree {

    public static class AVLNode {
        public Book book;
        public int height;
        public AVLNode left;
        public AVLNode right;

        public AVLNode(Book book) {
            this.book = book;
            this.height = 1;
        }
    }

    private AVLNode root;

    public AVLTree() {
        this.root = null;
    }

    public AVLNode getRoot() {
        return root;
    }

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    private AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }

    public void insert(Book book) {
        root = insert(root, book);
    }

    private AVLNode insert(AVLNode node, Book book) {
        if (node == null) {
            return new AVLNode(book);
        }

        int cmp = book.getIsbn().compareTo(node.book.getIsbn());
        if (cmp < 0) {
            node.left = insert(node.left, book);
        } else if (cmp > 0) {
            node.right = insert(node.right, book);
        } else {
            node.book = book;
            return node;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        if (balance > 1 && book.getIsbn().compareTo(node.left.book.getIsbn()) < 0) {
            return rightRotate(node);
        }

        if (balance < -1 && book.getIsbn().compareTo(node.right.book.getIsbn()) > 0) {
            return leftRotate(node);
        }

        if (balance > 1 && book.getIsbn().compareTo(node.left.book.getIsbn()) > 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        if (balance < -1 && book.getIsbn().compareTo(node.right.book.getIsbn()) < 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    public Book search(String isbn) {
        AVLNode result = search(root, isbn);
        return result == null ? null : result.book;
    }

    private AVLNode search(AVLNode node, String isbn) {
        if (node == null || node.book.getIsbn().equals(isbn)) {
            return node;
        }

        if (isbn.compareTo(node.book.getIsbn()) < 0) {
            return search(node.left, isbn);
        } else {
            return search(node.right, isbn);
        }
    }

    public void delete(String isbn) {
        root = delete(root, isbn);
    }

    private AVLNode delete(AVLNode root, String isbn) {
        if (root == null) {
            return root;
        }

        int cmp = isbn.compareTo(root.book.getIsbn());
        if (cmp < 0) {
            root.left = delete(root.left, isbn);
        } else if (cmp > 0) {
            root.right = delete(root.right, isbn);
        } else {
            if ((root.left == null) || (root.right == null)) {
                AVLNode temp = (root.left != null) ? root.left : root.right;

                if (temp == null) {
                    temp = root;
                    root = null;
                } else {
                    root = temp;
                }
            } else {
                AVLNode temp = minValueNode(root.right);
                root.book = temp.book;
                root.right = delete(root.right, temp.book.getIsbn());
            }
        }

        if (root == null) {
            return root;
        }

        root.height = Math.max(height(root.left), height(root.right)) + 1;

        int balance = getBalance(root);

        if (balance > 1 && getBalance(root.left) >= 0) {
            return rightRotate(root);
        }

        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }

        if (balance < -1 && getBalance(root.right) <= 0) {
            return leftRotate(root);
        }

        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }

        return root;
    }

    private AVLNode minValueNode(AVLNode node) {
        AVLNode current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        inOrder(root, books);
        return books;
    }

    private void inOrder(AVLNode node, List<Book> list) {
        if (node != null) {
            inOrder(node.left, list);
            list.add(node.book);
            inOrder(node.right, list);
        }
    }
}
