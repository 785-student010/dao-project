package la.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import la.bean.ItemBean;
import la.dao.DAOException;
import la.dao.ItemDAO2;

@WebServlet("/ItemServlet2")
public class ItemServlet2 extends HttpServlet {

	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		try {
			//リクエストパラメーターの文字コード（エンコーディング）を設定 送られてきたもの servletが最初にやること
			request.setCharacterEncoding("UTF-8");
			// パラメータの解析
			String action = request.getParameter("action");//actionキーを呼び出す
			// モデルのDAOを生成
			ItemDAO2 dao = new ItemDAO2();
			// パラメータなしの場合は全レコード表示
			if (action == null || action.length() == 0) {
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// addは追加
			else if (action.equals("add")) {
				String name = request.getParameter("name");
				int price = Integer.parseInt(request.getParameter("price"));
				dao.addItem(name, price);
				// 追加後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// sortはソート
			else if (action.equals("sort")) {
				String key = request.getParameter("key");
				List<ItemBean> list = new ArrayList<>();

				HttpSession session = request.getSession();
				int minPrice = 0, maxPrice = 0;
				String name = null;

				try {
					if (session.getAttribute("minPrice") != null) {
						minPrice = (int) session.getAttribute("minPrice");
					} else {
						minPrice = 0;
					}
					if (session.getAttribute("maxPrice") != null) {
						maxPrice = (int) session.getAttribute("maxPrice");
					} else {
						maxPrice = 0;
					}
					if (session.getAttribute("minPrice") != null) {
						name = (String) session.getAttribute("name1");
					} else {
						name = null;
					}
				} catch (NumberFormatException e) {
					e.printStackTrace();
				}

				if ((minPrice == 0) && (maxPrice == 0) && (name == null)) {//条件分のなかは＝２個
					if (key.equals("price_asc")) {
						list = dao.sortPrice(true);
					} else {
						list = dao.sortPrice(false);
					}
				} else {
					if (key.equals("price_asc")) {
						list = dao.sortAndFind(true, minPrice, maxPrice, name);
					} else {
						list = dao.sortAndFind(false, minPrice, maxPrice, name);
					}

				}

				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");

			}
			// searchは検索
			else if (action.equals("search")) {
				int minPrice = 0;
				int maxPrice = 0;
				String name1 = request.getParameter("name1");
				//minPriceがnull（空欄）じゃなかったら
				try {
					if (!request.getParameter("minPrice").equals("")) {
						//そのままminPriceで表示
						minPrice = Integer.parseInt(request.getParameter("minPrice"));
						//空欄だったら
					} else {
						//空欄(null)のままではなく０を入れる
						minPrice = 0;
					}
					//maxPriceがnull（空欄）じゃなかったら
					if (!request.getParameter("maxPrice").equals("")) {
						//そのままmaxPriceで表示
						maxPrice = Integer.parseInt(request.getParameter("maxPrice"));
						//空欄だったら
					} else {
						//空欄(null)のままではなく０を入れる
						maxPrice = 0;
					}
				} catch (NumberFormatException e) {
					e.printStackTrace();
				}

				HttpSession session = request.getSession();
				session.setAttribute("name1", name1);
				session.setAttribute("minPrice", minPrice);
				session.setAttribute("maxPrice", maxPrice);

				// name1が空欄ならnullにする
				if (name1 != null && name1.isEmpty()) {
					name1 = null;
				}

				// 全部findByPriceで検索
				List<ItemBean> list = dao.findByPrice(minPrice, maxPrice, name1);
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");

			}

			//				//name1が入っていないときはfindByPriceにいってほしい
			//				if(name1 == null || name1.isEmpty()) {
			//					List<ItemBean>list = dao.findByPrice(minPrice,maxPrice,name1);
			//					request.setAttribute("items", list);
			//					gotoPage(request, response, "/showItem2.jsp");
			//					
			//				//それ以外（name1が入っているとき）はfindByNameにいってほしい
			//				} else {
			//					List<ItemBean>list = dao.findByName(name1);
			//					request.setAttribute("items", list);
			//					gotoPage(request, response, "/showItem2.jsp");
			//				}
			//			} 

			// deleteは削除
			else if (action.equals("delete")) {
				//リクエストパラメーターの取得
				int code = Integer.parseInt(request.getParameter("code"));
				//dao.deleteByPrimaryKey(code)
				dao.deleteByPrimaryKey(code);
				// 削除後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}

			else if (action.equals("update")) {
				//リクエストパラメーターの取得
				int price1 = Integer.parseInt(request.getParameter("price1"));
				int code1 = Integer.parseInt(request.getParameter("code1"));

				dao.updatePrice(code1, price1);
				// 修正後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");

			} else {
				request.setAttribute("message", "正しく操作してください。");
				gotoPage(request, response, "/errInternal.jsp");
			}
		} catch (DAOException e) {
			e.printStackTrace();
			request.setAttribute("message", "内部エラーが発生しました。");
			gotoPage(request, response, "/errInternal.jsp");
		}

	}

	private void gotoPage(HttpServletRequest request,
			HttpServletResponse response, String page) throws ServletException,
			IOException {
		RequestDispatcher rd = request.getRequestDispatcher(page);
		rd.forward(request, response);
	}

	protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);//doGedの呼び出し
	}
}