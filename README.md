# Java Servlet Temelleri (UserInfoServlet Bağlamında)

Bu proje, [02-Servlet-Basics.pdf](./02-Servlet-Basics.pdf) içeriğini temel alarak hazırlanmış küçük ama öğretici bir Java Servlet örneğidir. Merkezde yer alan [`UserInfoServlet`](./main/java/com/example/servletdemo/UserInfoServlet.java), bir formu tarayıcıya sunar, kullanıcıdan veri alır, gelen isteği işler ve istemciye hem HTML hem de plain-text çıktı üretebilir.

> [!NOTE]
> Proje özellikle Servlet temellerini göstermek için sade tutulmuştur. Amaç modern bir web arayüzü kurmak değil; `request`, `response`, URL mapping, lifecycle ve helper-class mantığını görünür hale getirmektir.

## Projenin Amacı

Bu örnek proje şu temel Servlet kavramlarını tek bir uygulama üzerinde göstermeyi hedefler:

- `HttpServlet` üzerinden GET ve POST isteklerini işlemek
- `HttpServletRequest` ile form verileri ve request header bilgilerini okumak
- `HttpServletResponse` ile content type, status code ve response header ayarlamak
- `web.xml` ve `@WebServlet` ile URL tanımlamak
- `init`, `doGet`, `doPost`, `destroy` yaşam döngüsünü örneklemek
- Tekrarlayan HTML parçalarını yardımcı sınıfa taşıyarak daha düzenli kod yazmak

## Proje Yapısı

- [`UserInfoServlet.java`](./main/java/com/example/servletdemo/UserInfoServlet.java): Uygulamanın ana servlet sınıfıdır.
- [`ServletUtilities.java`](./main/java/com/example/servletdemo/ServletUtilities.java): Ortak HTML üretimi ve küçük yardımcı metotları içerir.
- [`web.xml`](./main/webapp/WEB-INF/web.xml): Servlet'in klasik deployment descriptor üzerinden URL eşlemesini yapar.
- [`pom.xml`](./pom.xml): Maven yapılandırmasını içerir.
- [`02-Servlet-Basics.pdf`](./02-Servlet-Basics.pdf): Projenin temel aldığı ders notudur.

## Servlet Nedir?

Servlet, sunucu tarafında çalışan ve HTTP isteklerine cevap üreten Java sınıfıdır. Bu projede [`UserInfoServlet`](./main/java/com/example/servletdemo/UserInfoServlet.java), tarayıcıdan gelen isteği alır ve iki temel nesne ile çalışır:

- `HttpServletRequest`: İstemciden gelen bilgileri taşır. Form alanları, query string ve request header bilgileri buradan okunur.
- `HttpServletResponse`: Tarayıcıya dönecek yanıtı oluşturur. İçerik tipi, HTTP durumu, response header'ları ve çıktı akışı burada yönetilir.

PDF'in 6. sayfasındaki özetle uyumlu olarak servlet hem açık verileri hem de örtük bilgileri işler:

- Açık veri: `request.getParameter(...)`
- Örtük veri: `request.getHeader(...)`
- Çıktı üretimi: `response.getWriter()`
- Response ayarları: `response.setContentType(...)`, `response.setHeader(...)`, `response.setStatus(...)`

## Yaşam Döngüsü

Servlet container, bu sınıfı belli bir yaşam döngüsü içinde yönetir:

1. `init()`
   Servlet ilk kez yüklendiğinde bir defa çalışır.
2. `doGet()` / `doPost()`
   Her yeni istekte çağrılır.
3. `destroy()`
   Servlet bellekten kaldırılmadan hemen önce çalışır.

Projede bu akış doğrudan görülebilir:

- `init()` içinde başlangıç log'u yazılır
- `doGet()` ve `doPost()` içinde istek işlenir
- `destroy()` içinde kapanış log'u yazılır

PDF'in 26. sayfasındaki yaşam döngüsü anlatımı bu bölüme karşılık gelir.

## İstek İşleme Mantığı

[`UserInfoServlet.java`](./main/java/com/example/servletdemo/UserInfoServlet.java) içinde akış şu şekildedir:

1. Servlet önce temel response ayarlarını yapar.
2. Form henüz gönderilmediyse kullanıcıya giriş ekranı gösterilir.
3. Form gönderildiyse gelen verilere göre çıktı üretilir.
4. `view=text` parametresi varsa HTML yerine plain-text cevap döndürülür.

Bu yaklaşım, PDF'teki hem basit text servlet hem de HTML üreten servlet örneklerini tek proje içinde birleştirir.

## `doGet()` ve `doPost()` İlişkisi

Projede `doPost()` doğrudan `doGet()` metoduna yönlendirme yapar:

```java
@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    doGet(request, response);
}
```

Bu yaklaşım PDF'in 27. sayfasındaki öneriyle uyumludur. Eğer GET ve POST sonunda benzer bir çıktı üretilecekse, aynı kodu iki farklı metoda kopyalamak yerine ortak akış tek yerde toplanır.

## HTML ve Plain-Text Çıktı

Projede iki farklı response türü vardır:

- HTML response
  Form gönderildikten sonra sonuçlar kart yapısı içinde gösterilir.
- Plain-text response
  Formdaki ikinci buton kullanıldığında sade metin çıktısı döner.

Bu sayede PDF'teki şu iki örnek birlikte görülebilir:

- Basit text üreten servlet
- HTML sayfası üreten servlet

## Helper Class Kullanımı

[`ServletUtilities.java`](./main/java/com/example/servletdemo/ServletUtilities.java), PDF'in helper-class yaklaşımını takip eder. Tekrarlayan HTML üretimi servlet içinde dağılmak yerine bu sınıfta toplanmıştır.

Bu sınıfta örnek olarak şunlar bulunur:

- `headWithTitle(...)`
- `pageStart(...)`
- `pageEnd()`
- `cardStart(...)`
- `cardEnd()`
- `listItem(...)`
- `tableRow(...)`
- `escapeHtml(...)`

Bu yapı iki fayda sağlar:

- Servlet sınıfı daha okunabilir hale gelir
- Tekrarlayan markup üretimi daha kontrollü olur

## URL Mapping

Projede aynı servlet mantığını göstermek için iki farklı URL tanımlama yaklaşımı kullanılmıştır:

### 1. `web.xml` ile Mapping

[`web.xml`](./main/webapp/WEB-INF/web.xml) içinde servlet şu adrese bağlanır:

- `/user-info`

Bu yöntem PDF'in 22-23. sayfalarındaki klasik deployment descriptor yaklaşımını temsil eder.

### 2. `@WebServlet` ile Mapping

[`UserInfoServlet.java`](./main/java/com/example/servletdemo/UserInfoServlet.java) içinde annotation ile ikinci bir adres tanımlanır:

- `/user-info-annotated`

Bu yöntem PDF'in 20-21. sayfalarındaki annotation tabanlı URL tanımını temsil eder.

## Request ve Response Üzerindeki Önemli Noktalar

Projede özellikle şu kavramlar görünür hale getirilmiştir:

| Kod Yapısı | Amaç |
| :--- | :--- |
| `request.getParameter(...)` | Form verilerini okumak |
| `request.getHeaderNames()` | Gelen request header'larını listelemek |
| `response.setContentType(...)` | Dönen içeriğin tipini belirtmek |
| `response.setStatus(HttpServletResponse.SC_OK)` | HTTP durum kodu tanımlamak |
| `response.setHeader("Cache-Control", "no-store")` | Cache etkisini azaltmak |
| `response.setHeader("X-Servlet-Demo", ...)` | Özel response header göstermek |
| `log(...)` | Sunucu log'una debug bilgisi yazmak |

Bu tablo PDF'in özellikle 6, 10, 15 ve 28. sayfalarındaki kavramlarla uyumludur.

## Kodun Gösterdiği Eğitimsel Noktalar

Bu örnek proje teknik olarak küçük olsa da eğitim açısından şu mesajları net verir:

- Servlet sadece form verisi okumaz, request header bilgilerini de işleyebilir.
- Servlet sadece HTML dönmek zorunda değildir, text çıktı da üretebilir.
- `service()` metodunu override etmeden `doGet()` ve `doPost()` üzerinden çalışmak daha doğrudur.
- Tekrarlayan yapıların helper sınıfa taşınması kod kalitesini artırır.
- URL mapping hem annotation ile hem de `web.xml` ile yapılabilir.

## Nasıl Çalıştırılır?

Projeyi çalıştırmak için kısa yol:

1. Eclipse'te projeyi Maven projesi olarak açın.
2. `Apache Tomcat 9` ekleyin.
3. Projeyi `Run on Server` ile başlatın.
4. Tarayıcıda aşağıdaki adreslerden birini açın:

```text
http://localhost:8081/servletdemo/user-info
http://localhost:8081/servletdemo/user-info-annotated
```

> [!IMPORTANT]
> Proje `javax.servlet` kullandığı için `Tomcat 9` ile çalıştırılmalıdır. `Tomcat 10+` sürümlerinde `jakarta.servlet` paket yapısına geçildiğinden doğrudan uyumlu değildir.

### Hızlı Test

- Formu doldurup `Send HTML Response` butonuna basarsanız HTML sonuç ekranı açılır.
- `Send Plain Text Response` butonuna basarsanız plain-text sonuç döner.
- Sonuç ekranında request bilgileri, header'lar ve response metadata görülebilir.

## Sonuç

Bu proje, Servlet'e yeni başlayan biri için iyi bir başlangıç örneğidir. Hem PDF'teki temel konuları pratiğe döker hem de tek dosyada kalabalıklaşmadan okunabilir bir yapı sunar. Özellikle request/response mantığını, URL mapping farklarını ve helper class kullanımını birlikte görmek isteyenler için yararlı bir örnektir.
