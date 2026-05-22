//
//package validators;
//
//import java.sql.*;
//import java.util.*;
//import java.util.Locale;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.aventstack.extentreports.ExtentTest;
//
//import reports.ExtentCucumberListener;
//
//public class ApiDataValidator {
//
//    private static final ObjectMapper MAPPER = new ObjectMapper();
//
//    // ===================== MYSQL CONFIG =====================
//    private static final String MYSQL_URL =
//            "jdbc:mysql://10.10.2.45:3306/";
//    private static final String MYSQL_USER = "root";
//    private static final String MYSQL_PASSWORD = "dhi123";
//    // =======================================================
//
//    public static boolean validate(String requestJson,
//                                   String responseJson,
//                                   String dbName,          // kept for signature compatibility
//                                   String tableName,
//                                   String[] excludeKeys,
//                                   String[] globalExcludes) {
//
//        ExtentTest test = ExtentCucumberListener.getCurrentScenario();
//
//        try {
//            // ---------------- Parse response ----------------
//            Map<String, Object> respMap = parseToMap(responseJson);
//            Object id = respMap.get("id");
//
//            if (id == null) {
//                if (test != null)
//                    test.fail("❌ No 'id' found in response. Cannot fetch DB row.");
//                return false;
//            }
//
//            if (test != null)
//                test.info("Auto MySQL fetch by id = " + id);
//
//            // ---------------- Parse request ----------------
//            Map<String, Object> reqMap = parseToMap(requestJson);
//
//            // ---------------- Fetch DB row ----------------
//            Map<String, Object> dbMap = fetchMySqlRow(dbName, tableName, id.toString());
//
//
//            if (dbMap == null || dbMap.isEmpty()) {
//                if (test != null)
//                    test.fail("❌ No DB row found for id=" + id);
//                return false;
//            }
//
//            // ---------------- Normalize excludes ----------------
////            Set<String> globalTop = new HashSet<>();
////            if (globalExcludes != null) {
////                for (String g : globalExcludes) {
////                    if (g != null && !g.trim().isEmpty())
////                        globalTop.add(g.trim().toLowerCase(Locale.ROOT));
////                }
////            }
//            Set<String> globalTop = new HashSet<>();
//            if (globalExcludes != null) {
//                for (String g : globalExcludes) {
//                    if (g != null && !g.trim().isEmpty())
//                        globalTop.add(normalizeKey(g.trim()));
//                }
//            }
//
//
//            // ---------------- Copy maps ----------------
//            Map<String, Object> reqDisplay  = deepCopy(reqMap);
//            Map<String, Object> respDisplay = deepCopy(respMap);
//            Map<String, Object> dbDisplay   = deepCopy(dbMap);
//
//            Map<String, Object> reqCompare  = deepCopy(reqMap);
//            Map<String, Object> respCompare = deepCopy(respMap);
//            Map<String, Object> dbCompare   = deepCopy(dbMap);
//
//            // ---------------- Remove global excludes ----------------
//            removeKeys(reqCompare, globalTop);
//            removeKeys(respCompare, globalTop);
//            removeKeys(dbCompare, globalTop);
//
//            // ---------------- Flatten ----------------
//            Map<String, String> reqFlat  = flatten(reqDisplay);
//            Map<String, String> respFlat = flatten(respDisplay);
//            Map<String, String> dbFlat   = flatten(dbDisplay);
//            
//            reqFlat  = deepFlatten(reqDisplay);
//            respFlat = deepFlatten(respDisplay);
//            dbFlat   = deepFlatten(dbDisplay);
//
//            
////            Map<String,String> reqNorm  = flattenNormalized(reqCompare);
////            Map<String,String> respNorm = flattenNormalized(respCompare);
////            Map<String,String> dbNorm   = flattenNormalized(dbCompare);
//            Map<String,String> reqNorm  = deepFlattenNormalized(reqCompare);
//            Map<String,String> respNorm = deepFlattenNormalized(respCompare);
//            Map<String,String> dbNorm   = deepFlattenNormalized(dbCompare);
//
//
//
//            // ---------------- Request-only excludes ----------------
////            Set<String> reqExclude = new HashSet<>();
////            if (excludeKeys != null) {
////                for (String k : excludeKeys) {
////                    if (k != null && !k.trim().isEmpty())
////                        reqExclude.add(k.trim());
////                }
////            }
//            Set<String> reqExclude = new HashSet<>();
//            if (excludeKeys != null) {
//                for (String k : excludeKeys) {
//                    if (k != null && !k.trim().isEmpty())
//                        reqExclude.add(normalizeKey(k.trim()));
//                }
//            }
//
//
//            // ---------------- Key ordering ----------------
//            LinkedHashSet<String> keys = new LinkedHashSet<>();
//            keys.addAll(dbFlat.keySet());
//            keys.addAll(respFlat.keySet());
//            keys.addAll(reqFlat.keySet());
//
//            int pass = 0, fail = 0;
//
//            StringBuilder html = new StringBuilder();
//            html.append("<table border='1' style='border-collapse:collapse;width:100%;font-size:13px;'>")
//                .append("<tr style='background:#f3f3f3;font-weight:bold;'>")
//                .append("<td>Key</td><td>Request</td><td>Response</td><td>DB</td><td>Status</td>")
//                .append("</tr>");
//
//            // ===================== ROW LOOP =====================
//            for (String k : keys) {
//
////                String r = reqFlat.getOrDefault(k, "—");
////                String s = respFlat.getOrDefault(k, "—");
////                String d = dbFlat.getOrDefault(k, "—");
//            	String r = reqNorm.getOrDefault(normalizeKey(k), "—");
//            	String s = respNorm.getOrDefault(normalizeKey(k), "—");
//            	String d = dbNorm.getOrDefault(normalizeKey(k), "—");
//
//
////                boolean exclReq = reqExclude.contains(k);
//            	boolean exclReq = reqExclude.contains(normalizeKey(k));
//
//                boolean eqRS = Objects.equals(r, s);
//                boolean eqSD = Objects.equals(s, d);
//
//                String statusText;
//                String rowColor;
//
////                if (globalTop.contains(k.toLowerCase()))
//                if (globalTop.contains(normalizeKey(k)))
//                {
//                    statusText = "EXCL(ALL)";
//                    rowColor = "#fff4e5";   // orange
//                    pass++;
//                } else if (exclReq) {
//                    if (eqSD) {
//                        statusText = "EXCL(REQ)-PASS";
//                        rowColor = "#eef4ff"; // blue
//                        pass++;
//                    } else {
//                        statusText = "FAIL";
//                        rowColor = "#ffeaea"; // red
//                        fail++;
//                    }
//                } else {
//                    if (eqRS && eqSD) {
//                        statusText = "PASS";
//                        rowColor = "#e9f7ec"; // green
//                        pass++;
//                    } else {
//                        statusText = "FAIL";
//                        rowColor = "#ffeaea"; // red
//                        fail++;
//                    }
//                }
//
//                html.append("<tr style='background:" + rowColor + ";'>")
//                    .append(td(k))
//                    .append(td(r))
//                    .append(td(s))
//                    .append(td(d))
//                    .append(statusTd(statusText))
//                    .append("</tr>");
//            }
//
//            html.append("</table>");
//
//            if (test != null) {
//                if (fail == 0)
//                    test.pass("✅ MySQL Validation PASSED<br>" + html);
//                else
//                    test.fail("❌ MySQL Validation FAILED<br>" + html);
//            }
//
//            return fail == 0;
//
//        } catch (Exception e) {
//            if (test != null)
//                test.fail("Validator exception: " + e.getMessage());
//            e.printStackTrace();
//            return false;
//        }
//    }
//
//    // ===================== MYSQL FETCH =====================
//    private static Map<String, Object> fetchMySqlRow(String dbName, String table, String id){
//
//
//        Map<String, Object> row = new LinkedHashMap<>();
//        String sql = "SELECT * FROM " + table + " WHERE id = ? LIMIT 1";
//
//        String url = MYSQL_URL + dbName;
//        try (Connection con = DriverManager.getConnection(url, MYSQL_USER, MYSQL_PASSWORD);
//
//             PreparedStatement ps = con.prepareStatement(sql)) {
//
//            ps.setString(1, id);
//            ResultSet rs = ps.executeQuery();
//            ResultSetMetaData md = rs.getMetaData();
//
//            if (rs.next()) {
//                for (int i = 1; i <= md.getColumnCount(); i++) {
//                    row.put(md.getColumnName(i), rs.getObject(i));
//                }
//            }
//
//        } catch (Exception e) {
//            ExtentTest t = ExtentCucumberListener.getCurrentScenario();
//            if (t != null)
//                t.warning("MySQL fetch error: " + e.getMessage());
//        }
//        return row;
//    }
//
//    // ===================== HELPERS =====================
//    private static Map<String, Object> parseToMap(String json) throws Exception {
//        if (json == null || json.isBlank())
//            return new HashMap<>();
//        return MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
//    }
//
//    private static Map<String, Object> deepCopy(Map<String, Object> src) {
//        return src == null ? new LinkedHashMap<>() : new LinkedHashMap<>(src);
//    }
//
//    private static void removeKeys(Map<String, Object> map, Set<String> keysLower) {
//        if (map == null) return;
//        map.keySet().removeIf(k -> keysLower.contains(k.toLowerCase(Locale.ROOT)));
//    }
//
//    private static Map<String, String> flatten(Map<String, Object> map) {
//        Map<String, String> out = new LinkedHashMap<>();
//        if (map == null) return out;
//        for (Map.Entry<String, Object> e : map.entrySet()) {
//            out.put(e.getKey(), String.valueOf(e.getValue()));
//        }
//        return out;
//    }
//
//    private static String td(String v) {
//        return "<td style='padding:6px;'>" + escape(v) + "</td>";
//    }
//
//    private static String statusTd(String s) {
//        return "<td style='padding:6px;font-weight:bold;text-align:center;'>"
//                + escape(s) + "</td>";
//    }
//
//    private static String escape(String s) {
//        if (s == null) return "";
//        return s.replace("&", "&amp;")
//                .replace("<", "&lt;")
//                .replace(">", "&gt;");
//    }
//    
// // ===================== AUTO NORMALIZATION ADD-ON =====================
//
//    private static final Map<String,String> KEY_ALIAS = new HashMap<>();
//    static {
//        KEY_ALIAS.put("documentuuid","documentuuid");
//        KEY_ALIAS.put("documentUuid".toLowerCase(),"documentuuid");
//
//        KEY_ALIAS.put("documentmetadata.id","documentmetadata_id");
//        KEY_ALIAS.put("documentmetadata.documentid","documentmetadata_id");
//        KEY_ALIAS.put("documentmetadata_documentid","documentmetadata_id");
//        
//     // DocumentGroup FK mapping
//        KEY_ALIAS.put("document.id", "document_id");
//        KEY_ALIAS.put("documentid", "document_id");
//        KEY_ALIAS.put("document_id", "document_id");
//
//        KEY_ALIAS.put("documentuuid", "documentUUID");
//        KEY_ALIAS.put("document_uuid", "documentUUID");
//        KEY_ALIAS.put("documentUuid".toLowerCase(), "documentUUID");
//        KEY_ALIAS.put("documentUUID".toLowerCase(), "documentUUID");
//
//    }
//    
//
////    private static String normalizeKey(String k){
////        if(k==null) return null;
////        return KEY_ALIAS.getOrDefault(
////                k.toLowerCase().replace("_","").replace(".",""),
////                k.toLowerCase().replace("_","").replace(".",""));
////        
////    }
//    private static String normalizeKey(String k) {
//        if (k == null) return null;
//
//        // convert camelCase → snake_case
//        String key = k.replaceAll("([a-z])([A-Z])", "$1_$2");
//
//        key = key.toLowerCase()
//                 .replace(".", "_")
//                 .replace("__", "_");
//
//        // remove all underscores for canonical compare
//        key = key.replace("_", "");
//
//        return key;
//    }
//
//
//
//
////    private static String normalizeValue(String v){
////        if(v==null) return "null";
////        if(v.contains("T")) return v.replace("T"," ").split("[+Z]")[0];
////        return v;
////    }
//    private static String normalizeValue(String v) {
//
//        if (v == null || v.equalsIgnoreCase("null") || v.isBlank())
//            return "null";
//
//        // 🔥 MySQL BIT driver returns byte array like [B@xxx
//        if (v.startsWith("[B@"))
//            return "1";   // treat as BIT(1)=1
//
//        // normalize booleans
//        if (v.equalsIgnoreCase("true"))
//            return "1";
//
//        if (v.equalsIgnoreCase("false"))
//            return "0";
//
//        // normalize numbers
//        if (v.equals("1") || v.equals("0"))
//            return v;
//
//        // timestamps
//        if (v.contains("T"))
//            return v.replace("T"," ").split("[+Z]")[0];
//
//        return v.trim();
//    }
//
//
//
//    private static Map<String,String> flattenNormalized(Map<String,Object> map){
//        Map<String,String> out = new LinkedHashMap<>();
//        if(map==null) return out;
//        for(Map.Entry<String,Object> e: map.entrySet()){
//            if(e.getValue() instanceof Map) continue;
//            out.put(normalizeKey(e.getKey()), normalizeValue(String.valueOf(e.getValue())));
//        }
//        return out;
//    }
//    
//    private static Map<String,String> deepFlatten(Map<String,Object> map){
//        Map<String,String> out = new LinkedHashMap<>();
//        deep("", map, out);
//        return out;
//    }
//
//    @SuppressWarnings("unchecked")
//    private static void deep(String prefix, Object value, Map<String,String> out){
//        if(value==null){
//            out.put(prefix,"null");
//            return;
//        }
//
//        if(value instanceof Map){
//            Map<String,Object> m = (Map<String,Object>) value;
//            for(String k : m.keySet()){
//                deep(prefix.isEmpty()? k : prefix+"."+k, m.get(k), out);
//            }
//            return;
//        }
//        out.put(prefix, String.valueOf(value));
//    }
//    
//    private static Map<String,String> deepFlattenNormalized(Map<String,Object> map){
//        Map<String,String> out = new LinkedHashMap<>();
//        deepNorm("", map, out);
//        return out;
//    }
//
//    @SuppressWarnings("unchecked")
//    private static void deepNorm(String prefix, Object val, Map<String,String> out){
//        if(val == null){
//            out.put(normalizeKey(prefix), "null");
//            return;
//        }
//
//        if(val instanceof Map){
//            Map<String,Object> m = (Map<String,Object>) val;
//            for(String k : m.keySet()){
//                deepNorm(prefix.isEmpty()? k : prefix+"."+k, m.get(k), out);
//            }
//            return;
//        }
//
//        out.put(normalizeKey(prefix), normalizeValue(String.valueOf(val)));
//    }
// // ===================== UNIVERSAL FK NORMALIZER =====================
// // ===================== DOCUMENT ID CANONICALIZER =====================
//    private static String normalizeDocumentId(String key){
//
//        if(key == null) return null;
//
//        String k = key.toLowerCase();
//
//        // document.id  → document_id
//        if(k.endsWith(".id") && k.contains("document"))
//            return "document_id";
//
//        // documentid / document_id / documentId → document_id
//        if(k.replace("_","").equals("documentid"))
//            return "document_id";
//
//        return key;
//    }
//
//
//
//}


package validators;

import java.sql.*;
import java.util.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.restassured.response.Response;

import com.aventstack.extentreports.ExtentTest;
import reports.ExtentCucumberListener;

public class ApiDataValidator {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String MYSQL_URL = "jdbc:mysql://10.10.2.45:3306/";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASSWORD = "dhi123";

    public static boolean validate(String requestJson,
                                   String responseJson,
                                   String dbName,
                                   String tableName,
                                   String[] excludeKeys,
                                   String[] globalExcludes) {

        ExtentTest test = ExtentCucumberListener.getCurrentScenario();

        try {

            Map<String,Object> respMap = parseToMap(responseJson);
            Object id = respMap.get("id");

            if(id == null){
                if(test!=null) test.fail("❌ No 'id' in response.");
                return false;
            }

            Map<String,Object> reqMap = parseToMap(requestJson);
            Map<String,Object> dbMap  = fetchMySqlRow(dbName, tableName, id.toString());

            Set<String> globalTop = new HashSet<>();

            if (globalExcludes != null) {
                for (String g : globalExcludes) {

                    if (g != null && !g.isBlank()) {

                        String gKey = normalizeKey(g.trim());

                        if (gKey.endsWith("*")) {
                            globalTop.add(gKey.substring(0, gKey.length() - 1)); 
                        } else {
                            globalTop.add(gKey);
                        }
                    }
                }
            }
            Set<String> reqExclude = new HashSet<>();
            if(excludeKeys!=null)
                for(String k: excludeKeys)
                    if(k!=null && !k.isBlank())
                        reqExclude.add(normalizeKey(k.trim()));

            // Safe display copy
            Set<String> reqExcludeDisplay = new HashSet<>(reqExclude);

            Map<String,String> reqNorm  = deepFlattenNormalized(reqMap);
            Map<String,String> respNorm = deepFlattenNormalized(respMap);
            Map<String,String> dbNorm   = deepFlattenNormalized(dbMap);

            LinkedHashSet<String> keys = new LinkedHashSet<>();
            keys.addAll(dbNorm.keySet());
            keys.addAll(reqNorm.keySet());
            keys.addAll(respNorm.keySet());
            

            int totalRows=0, passedRows=0, failedRows=0;

            StringBuilder html = new StringBuilder();
            html.append("<table border='1' width='100%' style='border-collapse:collapse;font-size:13px;'>")
                .append("<tr style='background:#f3f3f3;font-weight:bold;'>")
                .append("<td>Key</td><td>Request</td><td>Response</td><td>DB</td><td>Status</td></tr>");

            for(String k: keys){
                totalRows++;

                String r = reqNorm.getOrDefault(k,"—");
                String s = respNorm.getOrDefault(k,"—");
                String d = dbNorm.getOrDefault(k,"—");

                boolean exclReq = reqExclude.contains(k);
//                boolean exclAll = globalTop.contains(k);
//                boolean exclAll = globalTop.contains(k) ||
//                        globalTop.stream().anyMatch(g -> g.endsWith("*") && k.startsWith(g.replace("*","")));
                boolean exclAll = globalTop.contains(k) ||
                        globalTop.stream().anyMatch(prefix -> k.startsWith(prefix));

                boolean eqRS = Objects.equals(r,s);
                boolean eqSD = Objects.equals(s,d);

                String status,rowColor;

                if(exclAll){
                    status="EXCL(ALL)";
                    rowColor="#fff4e5";
                    passedRows++;
                }
                else if(exclReq){
                    if(eqSD){ status="EXCL(REQ)-PASS"; rowColor="#eef4ff"; passedRows++; }
                    else{ status="FAIL"; rowColor="#ffeaea"; failedRows++; }
                }
                else{
                    if(eqRS && eqSD){ status="PASS"; rowColor="#e9f7ec"; passedRows++; }
                    else{ status="FAIL"; rowColor="#ffeaea"; failedRows++; }
                }

                html.append("<tr style='background:"+rowColor+";'>")
                    .append(td(k)).append(td(r)).append(td(s)).append(td(d))
                    .append(statusTd(status)).append("</tr>");
            }

            // ---------- MODERN SUMMARY BANNER ----------
            String bannerColor = (failedRows == 0) ? "#1e8e3e" : "#d93025";
            String statusWord  = (failedRows == 0) ? "PASSED ✓" : "FAILED ✗";

            String summary =
                "<div style='padding:12px;margin-bottom:12px;border-left:6px solid " + bannerColor + ";" +
                "background:#ffffff;font-size:14px;'>" +
                "<div style='font-weight:bold;color:" + bannerColor + ";font-size:16px;margin-bottom:6px;'>" +
                "MySQL Validation " + statusWord + "</div>" +
                "<div><b>Validation Summary:</b> Total keys: " + totalRows +
                " | <span style='color:#1e8e3e'><b>Passed rows: " + passedRows + "</b></span>" +
                " | <span style='color:#d93025'><b>Failed rows: " + failedRows + "</b></span></div>" +
                "<div style='margin-top:6px;'><b>Excludes (request-only):</b> <span style='color:#1a73e8'>" + reqExcludeDisplay + "</span> " +
                "<b>Global excludes (removed from R/R/DB for comparison):</b> <span style='color:#e37400'>" + globalTop + "</span></div>" +
                "</div>";

            html.insert(0, summary).append("</table>");

            if(test!=null){
                if(failedRows==0) test.pass("✅ MySQL Validation PASSED<br>"+html);
                else test.fail("❌ MySQL Validation FAILED<br>"+html);
            }

            return failedRows==0;

        } catch(Exception e){
            if(test!=null) test.fail("Validator exception: "+e.getMessage());
            return false;
        }
    }

    // ---------------- Helpers ----------------

    private static Map<String,Object> fetchMySqlRow(String dbName,String table,String id){
        Map<String,Object> row = new LinkedHashMap<>();
        try(Connection con = DriverManager.getConnection(MYSQL_URL+dbName,MYSQL_USER,MYSQL_PASSWORD);
            PreparedStatement ps = con.prepareStatement("SELECT * FROM "+table+" WHERE id=? LIMIT 1")){
            ps.setString(1,id);
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            if(rs.next())
                for(int i=1;i<=md.getColumnCount();i++)
                    row.put(md.getColumnName(i),rs.getObject(i));
        }catch(Exception e){}
        return row;
    }

    private static Map<String,Object> parseToMap(String json) throws Exception{
        return (json==null||json.isBlank())?new HashMap<>():
                MAPPER.readValue(json,new TypeReference<Map<String,Object>>() {});
    }

    private static String normalizeKey(String k){
        return k.replaceAll("([a-z])([A-Z])","$1_$2").toLowerCase().replace(".","_").replace("_","");
    }

//    private static String normalizeValue(String v){
//        if(v==null||v.isBlank()) return "null";
//        if(v.startsWith("[B@")) return "1";
//        if(v.equalsIgnoreCase("true")) return "1";
//        if(v.equalsIgnoreCase("false")) return "0";
////        if(v.contains("T")) return v.replace("T"," ").split("[+Z]")[0];
//        if(v.matches(".*\\d{2}:\\d{2}:\\d{2}\\.\\d+.*")){
//            v = v.replaceAll("\\.\\d+", "");
//        }
//
//        // Handle ISO timestamps
//        if(v.contains("T"))
//            return v.replace("T"," ").split("[+Z]")[0];
//        return v.trim();
//    }
    private static String normalizeValue(String v){
        if(v==null||v.isBlank()) return "null";

        if(v.startsWith("[B@")) return "1";
        if(v.equalsIgnoreCase("true")) return "1";
        if(v.equalsIgnoreCase("false")) return "0";

        if(v.matches(".*\\d{2}:\\d{2}:\\d{2}\\.\\d+.*")){
            v = v.replaceAll("\\.\\d+", "");
        }

        if(v.contains("T"))
            return v.replace("T"," ").split("[+Z]")[0];

        return v.trim().replaceAll("\\s+","");
    }

    private static Map<String,String> deepFlattenNormalized(Map<String,Object> map){
        Map<String,String> out = new LinkedHashMap<>();
        deepNorm("",map,out);
        return out;
    }

    @SuppressWarnings("unchecked")
    private static void deepNorm(String p,Object v,Map<String,String> out){
        if(v==null){ out.put(normalizeKey(p),"null"); return; }
        if(v instanceof Map){
            ((Map<String,Object>)v).forEach((k,val)-> deepNorm(p.isEmpty()?k:p+"."+k,val,out));
        } else out.put(normalizeKey(p), normalizeValue(String.valueOf(v)));
    }

    private static String td(String v){ return "<td>"+v+"</td>"; }
    private static String statusTd(String v){ return "<td><b>"+v+"</b></td>"; }

    public static void validateQueryParamsInList(Response response, Object pathOrParams,
			Map<String, Object> optionalParams) {

		ExtentTest t = ExtentCucumberListener.getCurrentScenario();

		String listPath = null;
		Map<String, Object> expectedParams;

// ✅ Handle both usages
		if (pathOrParams instanceof String) {
			listPath = (String) pathOrParams;
			expectedParams = optionalParams;
		} else {
			expectedParams = (Map<String, Object>) pathOrParams;
		}

		boolean allMatch = true;
		List<Map<String, Object>> list = null;

// ✅ Explicit path
		if (listPath != null) {
			try {
				list = response.jsonPath().getList(listPath);
			} catch (Exception e) {
// ignore
			}
		}
// ✅ Auto detect
		else {
			try {
				Map<String, Object> embedded = response.jsonPath().getMap("_embedded");

				if (embedded != null && !embedded.isEmpty()) {
					String firstKey = embedded.keySet().iterator().next();
					listPath = "_embedded." + firstKey;
					list = response.jsonPath().getList(listPath);
				}
			} catch (Exception e) {
// ignore
			}
		}

// ✅ CASE 1: LIST validation
		if (list != null && !list.isEmpty()) {

			for (Map<String, Object> item : list) {

				for (Map.Entry<String, Object> entry : expectedParams.entrySet()) {

					String field = entry.getKey();
					Object expectedValue = entry.getValue();
					Object actual = item.get(field);

					boolean isMatch = validateAllValues(actual, expectedValue);

					String expectedStr = expectedValue == null ? "null" : expectedValue.toString();
					String actualStr = (actual instanceof List) ? actual.toString()
							: (actual == null ? "null" : actual.toString());

					if (!isMatch) {

						allMatch = false;

						if (t != null) {
							t.fail("❌ [ " + field + " ] expected=[ "  + expectedStr +  " ] and in the response=[ " + actualStr + " ]");
						}

					} else {
						if (t != null) {
							t.pass("✅ [ " + field + " ] expected=[ " + expectedStr + " ] and in the response=[ " + actualStr+ " ]");
						}
					}
				}
			}

		}
// ✅ CASE 2: OBJECT validation
		else {

			for (Map.Entry<String, Object> entry : expectedParams.entrySet()) {

				String field = entry.getKey();
				Object expectedValue = entry.getValue();
				Object actual = response.jsonPath().get(field);

				boolean isMatch = validateAllValues(actual, expectedValue);

				String expectedStr = expectedValue == null ? "null" : expectedValue.toString();
				String actualStr = (actual instanceof List) ? actual.toString()
						: (actual == null ? "null" : actual.toString());

				if (!isMatch) {

					allMatch = false;

					if (t != null) {
						t.fail("❌ [ " + field + " ] expected=[ "  + expectedStr +  " ] and in the response=[ "  + actualStr +  " ]");
					}

				} else {
					if (t != null) {
						t.pass("✅ [ " + field + " ] expected=[ "  + expectedStr +  " ] and in the response=[ "  + actualStr +  " ]");
					}
				}
			}
		}

		if (!allMatch) {
			throw new AssertionError("❌ Query param validation failed");
		}
	}

	private static boolean validateAllValues(Object actual, Object expected) {

		if (actual instanceof List) {

			List<?> list = (List<?>) actual;

			if (list.isEmpty())
				return false;

			for (Object val : list) {
				if (!Objects.equals(expected == null ? null : expected.toString(),
						val == null ? null : val.toString())) {
					return false; // ❌ any mismatch
				}
			}
			return true; // ✅ all matched
		}

		// ✅ Single value
		return Objects.equals(expected == null ? null : expected.toString(), actual == null ? null : actual.toString());
	}

//	private static boolean validateAllValues(Object actual, Object expected) {
//
//	    // ✅ If actual is list → check ANY match
//	    if (actual instanceof List) {
//
//	        List<?> list = (List<?>) actual;
//
//	        if (list.isEmpty()) return false;
//
//	        for (Object val : list) {
//	            if (Objects.equals(
//	                    expected == null ? null : expected.toString(),
//	                    val == null ? null : val.toString()
//	            )) {
//	                return true; // ✅ FOUND → PASS
//	            }
//	        }
//	        return false; // ❌ not found
//	    }
//
//	    // ✅ Single value
//	    return Objects.equals(
//	            expected == null ? null : expected.toString(),
//	            actual == null ? null : actual.toString()
//	    );
//	}   

}
