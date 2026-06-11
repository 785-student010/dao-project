package la.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import la.bean.ItemBean;

public class ItemDAO2 {
	// URL、ユーザ名、パスワードの準備
	private String url = "jdbc:postgresql:sample";
	private String user = "student";
	private String pass = "himitu";

	public ItemDAO2() throws DAOException {
		try {
			// JDBCドライバの登録
			Class.forName("org.postgresql.Driver");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			throw new DAOException("ドライバの登録に失敗しました。");
		}
	}

	public List<ItemBean> findAll() throws DAOException {
		// SQL文の作成
		String sql = "SELECT * FROM item";

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);
				// SQLの実行
				ResultSet rs = st.executeQuery();) {
			// 結果の取得
			List<ItemBean> list = new ArrayList<ItemBean>();
			while (rs.next()) {
				int code = rs.getInt("code");
				String name = rs.getString("name");
				int price = rs.getInt("price");
				ItemBean bean = new ItemBean(code, name, price);
				list.add(bean);
			}
			// 商品一覧をListとして返す
			return list;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの取得に失敗しました。");
		}
	}

	public List<ItemBean> sortPrice(boolean isAscending) throws DAOException {
		// SQL文の作成
		String sql;
		// ソートキーの指定
		if (isAscending)
			sql = "SELECT * FROM item ORDER BY price";
		else
			sql = "SELECT * FROM item ORDER BY price desc";

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);
				// SQLの実行
				ResultSet rs = st.executeQuery();) {
			// 結果の取得
			List<ItemBean> list = new ArrayList<ItemBean>();
			while (rs.next()) {
				int code = rs.getInt("code");
				String name = rs.getString("name");
				int price = rs.getInt("price");
				ItemBean bean = new ItemBean(code, name, price);
				list.add(bean);
			}
			// 商品一覧をListとして返す
			return list;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}

	public int addItem(String name, int price) throws DAOException {
		// SQL文の作成
		String sql = "INSERT INTO item(name, price) VALUES(?, ?)";

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);) {
			// 商品名と値段の指定
			st.setString(1, name);
			st.setInt(2, price);
			// SQLの実行
			int rows = st.executeUpdate();
			return rows;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}

	public List<ItemBean> findByPrice(int minPrice, int maxPrice, String name1) throws DAOException {
		// SQL文の作成
		String sql = null; //初期化

		//minPriceになにも入っていない（＝maxPriceには入っている)とき
		if (minPrice == 0) {
			//そのままmaxPrice以下を表示する
			sql = "SELECT * FROM item WHERE price <= ?";
			//maxPriceになにも入っていない（＝minPriceには入っている)とき
		} else if (maxPrice == 0) {
			//そのままminPrice以上を表示する
			sql = "SELECT * FROM item WHERE price >= ?";
			//それ以外（minもmaxも値が入っている）とき
		} else {
			sql = "SELECT * FROM item WHERE price >= ? and price <= ?";
		}
		if (name1 != null) {
			sql += " AND name LIKE ?";
		}

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);) {
			// 値段のセット
			if (name1 != null) {
				name1 = "%" + name1 + "%";
				if (minPrice == 0) {
					st.setInt(1, maxPrice);
					st.setString(2, name1);
				} else if (maxPrice == 0) {
					st.setInt(1, minPrice);
					st.setString(2, name1);
				} else {
					st.setInt(1, minPrice);
					st.setInt(2, maxPrice);
					st.setString(3, name1);
				}
			} else {
				if (minPrice == 0) {
					st.setInt(1, maxPrice);
				} else if (maxPrice == 0) {
					st.setInt(1, minPrice);
				} else {
					st.setInt(1, minPrice);
					st.setInt(2, maxPrice);
				}
			}

			try (// SQLの実行
					ResultSet rs = st.executeQuery();) {
				// 結果の取得
				List<ItemBean> list = new ArrayList<ItemBean>();
				while (rs.next()) {
					int code = rs.getInt("code");
					String name = rs.getString("name");
					int price = rs.getInt("price");
					ItemBean bean = new ItemBean(code, name, price);
					list.add(bean);
				}
				// 商品一覧をListとして返す
				return list;//検索に引っかかったものだけListにして返す
			} catch (SQLException e) {
				e.printStackTrace();
				throw new DAOException("レコードの操作に失敗しました。");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}

	public List<ItemBean> findByName(String name1) throws DAOException {
		// SQL文の作成
		String sql = "SELECT * FROM item WHERE name LIKE  ? ";

		try (
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);) {
			// 商品名と値段の指定
			st.setString(1, "%" + name1 + "%");

			try (// SQLの実行
					ResultSet rs = st.executeQuery();) {
				// 結果の取得
				List<ItemBean> list = new ArrayList<ItemBean>();
				while (rs.next()) {
					int code = rs.getInt("code");
					String name = rs.getString("name");
					int price = rs.getInt("price");
					ItemBean bean = new ItemBean(code, name, price);
					list.add(bean);
				}
				// 商品一覧をListとして返す
				return list;
			} catch (SQLException e) {
				e.printStackTrace();
				throw new DAOException("レコードの操作に失敗しました。");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}

	public int deleteByPrimaryKey(int key) throws DAOException {
		// SQL文の作成
		String sql = "DELETE FROM item WHERE code = ?";

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);) {
			// 主キーの指定
			st.setInt(1, key);
			// SQLの実行
			int rows = st.executeUpdate();
			return rows;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}

	public int updatePrice(int code1, int price1) throws DAOException {
		// SQL文の作成
		String sql = "UPDATE item SET price = ? WHERE code = ?";

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);) {
			// 商品名と値段の指定
			st.setInt(2, code1);
			st.setInt(1, price1);
			// SQLの実行
			int rows = st.executeUpdate();
			return rows;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}

	public List<ItemBean> sortAndFind(boolean isAscending, int minPrice, int maxPrice, String name1)
			throws DAOException {
		// SQL文の作成
		String sql = null; //初期化

		if (isAscending) {//低い方からの順番がtrue
			//minPriceになにも入っていない（＝maxPriceには入っている)とき
			if (minPrice == 0) {
				//そのままmaxPrice以下を表示する
				sql = "SELECT * FROM item WHERE price <= ?";
				//maxPriceになにも入っていない（＝minPriceには入っている)とき
			} else if (maxPrice == 0) {
				//そのままminPrice以上を表示する
				sql = "SELECT * FROM item WHERE price >= ?";
				//それ以外（minもmaxも値が入っている）とき
			} else {
				sql = "SELECT * FROM item WHERE price >= ? and price <= ?";
			}
			if (name1 != null) {//名前検索に入っていた時だけ
				sql += " AND name LIKE ?";
			}
			sql += " ORDER BY price";

		} else {//desc 高いほうから表示
			if (minPrice == 0) {
				//そのままmaxPrice以下を表示する
				sql = "SELECT * FROM item WHERE price <= ?";
				//maxPriceになにも入っていない（＝minPriceには入っている)とき
			} else if (maxPrice == 0) {
				//そのままminPrice以上を表示する
				sql = "SELECT * FROM item WHERE price >= ?";
				//それ以外（minもmaxも値が入っている）とき
			} else {
				sql = "SELECT * FROM item WHERE price >= ? and price <= ?";
			}
			if (name1 != null) {//名前検索に入っていた時だけ
				sql += " AND name LIKE ?";
			}
			sql += " ORDER BY price desc";

		}

		try (// データベースへの接続
				Connection con = DriverManager.getConnection(url, user, pass);
				// PreparedStatementオブジェクトの取得
				PreparedStatement st = con.prepareStatement(sql);) {
			// 値段のセット
			if (name1 != null) {
				name1 = "%" + name1 + "%";
				if (minPrice == 0) {
					st.setInt(1, maxPrice);
					st.setString(2, name1);
				} else if (maxPrice == 0) {
					st.setInt(1, minPrice);
					st.setString(2, name1);
				} else {
					st.setInt(1, minPrice);
					st.setInt(2, maxPrice);
					st.setString(3, name1);
				}
			} else {
				if (minPrice == 0) {
					st.setInt(1, maxPrice);
				} else if (maxPrice == 0) {
					st.setInt(1, minPrice);
				} else {
					st.setInt(1, minPrice);
					st.setInt(2, maxPrice);
				}
			}

			try (// SQLの実行
					ResultSet rs = st.executeQuery();) {
				// 結果の取得
				List<ItemBean> list = new ArrayList<ItemBean>();
				while (rs.next()) {
					int code = rs.getInt("code");
					String name = rs.getString("name");
					int price = rs.getInt("price");
					ItemBean bean = new ItemBean(code, name, price);
					list.add(bean);
				}
				// 商品一覧をListとして返す
				return list;//検索に引っかかったものだけListにして返す
			} catch (SQLException e) {
				e.printStackTrace();
				throw new DAOException("レコードの操作に失敗しました。");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new DAOException("レコードの操作に失敗しました。");
		}
	}
}