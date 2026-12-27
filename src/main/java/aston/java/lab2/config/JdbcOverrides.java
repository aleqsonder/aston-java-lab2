package aston.java.lab2.config;

public record JdbcOverrides(String url, String user, String password) {
	@Override
	public String toString() {
		return "JdbcOverrides[url=" + url + ", user=" + user + ", password=***]";
	}
}
