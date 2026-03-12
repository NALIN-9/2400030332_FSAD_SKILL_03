package com.example.hibernate;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;

public class ProductDAO {

    public Long save(Product product) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Long id = (Long) session.save(product);
            transaction.commit();
            return id;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            return null;
        }
    }

    public void saveAll(List<Product> products) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            for (Product p : products) {
                session.save(p);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    public Product get(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Product.class, id);
        }
    }

    public void update(Product product) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(product);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Product prod = session.get(Product.class, id);
            if (prod != null) {
                session.delete(prod);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // --- HQL Queries ---

    // 3. Retrieve all products sorted by price (Ascending and Descending)
    public List<Product> getProductsSortedByPrice(boolean ascending) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p ORDER BY p.price " + (ascending ? "ASC" : "DESC");
            Query<Product> query = session.createQuery(hql, Product.class);
            return query.list();
        }
    }

    // 4. Sort products by quantity (highest first)
    public List<Product> getProductsSortedByQuantityDesc() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p ORDER BY p.quantity DESC";
            Query<Product> query = session.createQuery(hql, Product.class);
            return query.list();
        }
    }

    // 5. Pagination using HQL
    public List<Product> getProductsPaginated(int firstResult, int maxResults) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p";
            Query<Product> query = session.createQuery(hql, Product.class);
            query.setFirstResult(firstResult);
            query.setMaxResults(maxResults);
            return query.list();
        }
    }

    // 6. Aggregate operations
    public Long countTotalProducts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(p) FROM Product p";
            Query<Long> query = session.createQuery(hql, Long.class);
            return query.uniqueResult();
        }
    }

    // 6b. Count products where quantity > 0
    public Long countProductsWithQuantityGreaterThanZero() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(p) FROM Product p WHERE p.quantity > 0";
            Query<Long> query = session.createQuery(hql, Long.class);
            return query.uniqueResult();
        }
    }
    
    // 6c. Count products grouped by description
    // 7. Group products by description
    public List<Object[]> countProductsGroupedByDescription() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT p.description, COUNT(p) FROM Product p GROUP BY p.description";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.list();
        }
    }

    // 6d. Find minimum and maximum price
    public Object[] getMinMaxPrice() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT MIN(p.price), MAX(p.price) FROM Product p";
            Query<Object[]> query = session.createQuery(hql, Object[].class);
            return query.uniqueResult();
        }
    }

    // 8. Filter products within a price range using WHERE
    public List<Product> getProductsInPriceRange(double min, double max) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice";
            Query<Product> query = session.createQuery(hql, Product.class);
            query.setParameter("minPrice", min);
            query.setParameter("maxPrice", max);
            return query.list();
        }
    }

    // 9. LIKE queries
    public List<Product> getProductsNameStartingWith(String prefix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p WHERE p.name LIKE :prefix";
            Query<Product> query = session.createQuery(hql, Product.class);
            query.setParameter("prefix", prefix + "%");
            return query.list();
        }
    }

    public List<Product> getProductsNameEndingWith(String suffix) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p WHERE p.name LIKE :suffix";
            Query<Product> query = session.createQuery(hql, Product.class);
            query.setParameter("suffix", "%" + suffix);
            return query.list();
        }
    }

    public List<Product> getProductsNameContaining(String pattern) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Product p WHERE p.name LIKE :pattern";
            Query<Product> query = session.createQuery(hql, Product.class);
            query.setParameter("pattern", "%" + pattern + "%");
            return query.list();
        }
    }

    public List<Product> getProductsNameWithExactLength(int length) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Using "_" wildcard which matches exactly one character
            String underscores = new String(new char[length]).replace("\0", "_");
            String hql = "FROM Product p WHERE p.name LIKE :exactString";
            Query<Product> query = session.createQuery(hql, Product.class);
            query.setParameter("exactString", underscores);
            return query.list();
        }
    }
}