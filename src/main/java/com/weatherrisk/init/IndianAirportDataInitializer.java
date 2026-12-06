package com.weatherrisk.init;

import com.weatherrisk.entity.Airport;
import com.weatherrisk.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * DataInitializer for Indian Airports.
 * Seeds all operational commercial, regional (UDAN), and major dual-use civil enclaves
 * across the 4 Indian Flight Information Regions (FIRs):
 * - VIDD / Delhi FIR (Northern India)
 * - VABF / Mumbai FIR (Western & Central India)
 * - VOMF / Chennai FIR (Southern India)
 * - VECF / Kolkata FIR (Eastern & North-Eastern India)
 *
 * Elevations are in feet MSL, Runway headings in degrees magnetic, and Lengths in feet.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class IndianAirportDataInitializer implements CommandLineRunner {

    private final AirportRepository airportRepository;

    @Override
    public void run(String... args) {
        seedIndianAirports();
    }

    private void seedIndianAirports() {
        log.info("Checking and seeding Indian airports into database...");

        List<Airport> indianAirports = List.of(
                // =========================================================================
                // 1. NORTHERN INDIA (Delhi FIR / VIDD)
                // =========================================================================
                Airport.builder().icaoCode("VIDP").name("Indira Gandhi International Airport, New Delhi")
                        .elevationFt(777.0).runwayHeading(280).runwayLengthFt(14534.0).build(),
                Airport.builder().icaoCode("VIAR").name("Sri Guru Ram Dass Jee International Airport, Amritsar")
                        .elevationFt(756.0).runwayHeading(340).runwayLengthFt(12004.0).build(),
                Airport.builder().icaoCode("VICG").name("Shaheed Bhagat Singh International Airport, Chandigarh")
                        .elevationFt(1012.0).runwayHeading(290).runwayLengthFt(10400.0).build(),
                Airport.builder().icaoCode("VILK").name("Chaudhary Charan Singh International Airport, Lucknow")
                        .elevationFt(405.0).runwayHeading(270).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIJP").name("Jaipur International Airport, Sanganer")
                        .elevationFt(1263.0).runwayHeading(270).runwayLengthFt(11500.0).build(),
                Airport.builder().icaoCode("VIBN").name("Lal Bahadur Shastri International Airport, Varanasi")
                        .elevationFt(266.0).runwayHeading(270).runwayLengthFt(9006.0).build(),
                Airport.builder().icaoCode("VISR").name("Sheikh ul-Alam International Airport, Srinagar")
                        .elevationFt(5429.0).runwayHeading(310).runwayLengthFt(12087.0).build(),
                Airport.builder().icaoCode("VIJU").name("Jammu Civil Enclave / Satwari Airport, Jammu")
                        .elevationFt(1029.0).runwayHeading(360).runwayLengthFt(6700.0).build(),
                Airport.builder().icaoCode("VIUX").name("Kushok Bakula Rimpochee Airport, Leh, Ladakh")
                        .elevationFt(10682.0).runwayHeading(250).runwayLengthFt(9022.0).build(),
                Airport.builder().icaoCode("VIDN").name("Jolly Grant Airport, Dehradun, Uttarakhand")
                        .elevationFt(1831.0).runwayHeading(260).runwayLengthFt(7021.0).build(),
                Airport.builder().icaoCode("VIJO").name("Jodhpur Airport, Rajasthan")
                        .elevationFt(717.0).runwayHeading(230).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VAUD").name("Maharana Pratap Airport, Udaipur / Dabok")
                        .elevationFt(1684.0).runwayHeading(260).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIAG").name("Agra Airport / Kheria Civil Enclave, Agra")
                        .elevationFt(551.0).runwayHeading(230).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIGR").name("Rajmata Vijaya Raje Scindia Airport, Gwalior")
                        .elevationFt(617.0).runwayHeading(240).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIKG").name("Kangra Airport / Gaggal Airport, Dharamshala")
                        .elevationFt(2525.0).runwayHeading(330).runwayLengthFt(4620.0).build(),
                Airport.builder().icaoCode("VISM").name("Shimla Airport, Jubbarhatti, Himachal Pradesh")
                        .elevationFt(5072.0).runwayHeading(160).runwayLengthFt(4100.0).build(),
                Airport.builder().icaoCode("VIBK").name("Nal Airport / Bikaner Airport, Rajasthan")
                        .elevationFt(750.0).runwayHeading(230).runwayLengthFt(8800.0).build(),
                Airport.builder().icaoCode("VIJR").name("Jaisalmer Airport, Rajasthan")
                        .elevationFt(825.0).runwayHeading(220).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIPT").name("Pantnagar Airport, Udham Singh Nagar, Uttarakhand")
                        .elevationFt(760.0).runwayHeading(280).runwayLengthFt(4500.0).build(),
                Airport.builder().icaoCode("VIBR").name("Bareilly Airport, Trishul Enclave, Uttar Pradesh")
                        .elevationFt(565.0).runwayHeading(290).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIKA").name("Kanpur Airport / Chakeri Civil Enclave")
                        .elevationFt(410.0).runwayHeading(270).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIBY").name("Mahayogi Gorakhnath Airport, Gorakhpur")
                        .elevationFt(259.0).runwayHeading(290).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIPP").name("Prayagraj Airport / Bamrauli Civil Enclave, Allahabad")
                        .elevationFt(322.0).runwayHeading(300).runwayLengthFt(8400.0).build(),
                Airport.builder().icaoCode("VIDX").name("Hindon Airport, Ghaziabad, NCR")
                        .elevationFt(700.0).runwayHeading(270).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIPK").name("Pathankot Airport, Punjab")
                        .elevationFt(1017.0).runwayHeading(190).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VIKO").name("Kota Airport, Rajasthan")
                        .elevationFt(897.0).runwayHeading(260).runwayLengthFt(4000.0).build(),
                Airport.builder().icaoCode("VEAY").name("Maharishi Valmiki International Airport, Ayodhya Dham")
                        .elevationFt(265.0).runwayHeading(270).runwayLengthFt(7218.0).build(),
                Airport.builder().icaoCode("VEKI").name("Kushinagar International Airport, Uttar Pradesh")
                        .elevationFt(260.0).runwayHeading(290).runwayLengthFt(10499.0).build(),

                // =========================================================================
                // 2. WESTERN & CENTRAL INDIA (Mumbai FIR / VABF)
                // =========================================================================
                Airport.builder().icaoCode("VABB").name("Chhatrapati Shivaji Maharaj International Airport, Mumbai")
                        .elevationFt(39.0).runwayHeading(270).runwayLengthFt(12008.0).build(),
                Airport.builder().icaoCode("VAAH").name("Sardar Vallabhbhai Patel International Airport, Ahmedabad")
                        .elevationFt(189.0).runwayHeading(230).runwayLengthFt(11500.0).build(),
                Airport.builder().icaoCode("VAPO").name("Pune International Airport / Lohegaon Air Force Station")
                        .elevationFt(1942.0).runwayHeading(280).runwayLengthFt(8333.0).build(),
                Airport.builder().icaoCode("VANP").name("Dr. Babasaheb Ambedkar International Airport, Nagpur")
                        .elevationFt(1033.0).runwayHeading(320).runwayLengthFt(10500.0).build(),
                Airport.builder().icaoCode("VAGO").name("Dabolim Airport / Goa International Airport")
                        .elevationFt(184.0).runwayHeading(260).runwayLengthFt(11345.0).build(),
                Airport.builder().icaoCode("VOGA").name("Manohar International Airport, Mopa, Goa")
                        .elevationFt(550.0).runwayHeading(270).runwayLengthFt(11483.0).build(),
                Airport.builder().icaoCode("VASU").name("Surat International Airport, Gujarat")
                        .elevationFt(16.0).runwayHeading(220).runwayLengthFt(9534.0).build(),
                Airport.builder().icaoCode("VABO").name("Vadodara Airport / Civil Aerodrome Harni")
                        .elevationFt(129.0).runwayHeading(220).runwayLengthFt(8100.0).build(),
                Airport.builder().icaoCode("VAID").name("Devi Ahilyabai Holkar International Airport, Indore")
                        .elevationFt(1849.0).runwayHeading(250).runwayLengthFt(9022.0).build(),
                Airport.builder().icaoCode("VABP").name("Raja Bhoj International Airport, Bhopal")
                        .elevationFt(1770.0).runwayHeading(300).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VARK").name("Rajkot International Airport, Hirasar, Gujarat")
                        .elevationFt(450.0).runwayHeading(230).runwayLengthFt(10000.0).build(),
                Airport.builder().icaoCode("VAJB").name("Jabalpur Airport / Dumna Airport, Madhya Pradesh")
                        .elevationFt(1624.0).runwayHeading(240).runwayLengthFt(6500.0).build(),
                Airport.builder().icaoCode("VAOZ").name("Ozar Airport, Nashik, Maharashtra")
                        .elevationFt(1900.0).runwayHeading(270).runwayLengthFt(10000.0).build(),
                Airport.builder().icaoCode("VAAU").name("Chhatrapati Sambhaji Nagar Airport, Aurangabad")
                        .elevationFt(1911.0).runwayHeading(270).runwayLengthFt(9300.0).build(),
                Airport.builder().icaoCode("VASH").name("Shirdi International Airport, Kakadi, Maharashtra")
                        .elevationFt(1850.0).runwayHeading(270).runwayLengthFt(8200.0).build(),
                Airport.builder().icaoCode("VAKP").name("Chhatrapati Rajaram Maharaj Airport, Kolhapur")
                        .elevationFt(2000.0).runwayHeading(250).runwayLengthFt(6330.0).build(),
                Airport.builder().icaoCode("VAND").name("Shri Guru Gobind Singh Ji Airport, Nanded")
                        .elevationFt(1230.0).runwayHeading(280).runwayLengthFt(7550.0).build(),
                Airport.builder().icaoCode("VABV").name("Bhavnagar Airport, Gujarat")
                        .elevationFt(43.0).runwayHeading(250).runwayLengthFt(6300.0).build(),
                Airport.builder().icaoCode("VABJ").name("Bhuj Airport / Shyamji Krishna Varma Enclave")
                        .elevationFt(257.0).runwayHeading(230).runwayLengthFt(8200.0).build(),
                Airport.builder().icaoCode("VAJM").name("Jamnagar Airport / Govardhanpur Air Force Station")
                        .elevationFt(69.0).runwayHeading(240).runwayLengthFt(8240.0).build(),
                Airport.builder().icaoCode("VAPR").name("Porbandar Airport, Gujarat")
                        .elevationFt(24.0).runwayHeading(270).runwayLengthFt(4500.0).build(),
                Airport.builder().icaoCode("VAKD").name("Keshod Airport, Junagadh, Gujarat")
                        .elevationFt(200.0).runwayHeading(230).runwayLengthFt(4500.0).build(),
                Airport.builder().icaoCode("VAKE").name("Kandla Airport / Deendayal Port Enclave, Gandhidham")
                        .elevationFt(96.0).runwayHeading(230).runwayLengthFt(5000.0).build(),
                Airport.builder().icaoCode("VADU").name("Diu Airport, Union Territory of DNH & DD")
                        .elevationFt(30.0).runwayHeading(230).runwayLengthFt(5974.0).build(),
                Airport.builder().icaoCode("VASL").name("Solapur Airport, Maharashtra")
                        .elevationFt(1586.0).runwayHeading(330).runwayLengthFt(6590.0).build(),
                Airport.builder().icaoCode("VAJL").name("Jalgaon Airport, Maharashtra")
                        .elevationFt(800.0).runwayHeading(270).runwayLengthFt(5577.0).build(),
                Airport.builder().icaoCode("VAJJ").name("Juhu Aerodrome, Mumbai, Maharashtra")
                        .elevationFt(9.0).runwayHeading(260).runwayLengthFt(3750.0).build(),
                Airport.builder().icaoCode("VAGD").name("Birsi Airport, Gondia, Maharashtra")
                        .elevationFt(1030.0).runwayHeading(220).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VIKS").name("Khajuraho Airport, Madhya Pradesh")
                        .elevationFt(728.0).runwayHeading(190).runwayLengthFt(7464.0).build(),

                // =========================================================================
                // 3. SOUTHERN INDIA (Chennai FIR / VOMF)
                // =========================================================================
                Airport.builder().icaoCode("VOBL").name("Kempegowda International Airport, Bengaluru, Karnataka")
                        .elevationFt(3000.0).runwayHeading(270).runwayLengthFt(13123.0).build(),
                Airport.builder().icaoCode("VOMM").name("Chennai International Airport, Meenambakkam, Tamil Nadu")
                        .elevationFt(52.0).runwayHeading(250).runwayLengthFt(12000.0).build(),
                Airport.builder().icaoCode("VOHS").name("Rajiv Gandhi International Airport, Shamshabad, Hyderabad")
                        .elevationFt(2024.0).runwayHeading(270).runwayLengthFt(13976.0).build(),
                Airport.builder().icaoCode("VOCI").name("Cochin International Airport, Nedumbassery, Kochi, Kerala")
                        .elevationFt(30.0).runwayHeading(270).runwayLengthFt(11155.0).build(),
                Airport.builder().icaoCode("VOTV").name("Thiruvananthapuram International Airport, Kerala")
                        .elevationFt(15.0).runwayHeading(320).runwayLengthFt(11148.0).build(),
                Airport.builder().icaoCode("VOCL").name("Calicut International Airport, Karipur, Kozhikode, Kerala")
                        .elevationFt(342.0).runwayHeading(280).runwayLengthFt(9383.0).build(),
                Airport.builder().icaoCode("VOKN").name("Kannur International Airport, Mattannur, Kerala")
                        .elevationFt(335.0).runwayHeading(250).runwayLengthFt(10007.0).build(),
                Airport.builder().icaoCode("VOCB").name("Coimbatore International Airport, Peelamedu, Tamil Nadu")
                        .elevationFt(1319.0).runwayHeading(230).runwayLengthFt(9744.0).build(),
                Airport.builder().icaoCode("VOMD").name("Madurai Airport, Tamil Nadu")
                        .elevationFt(461.0).runwayHeading(270).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VOTR").name("Tiruchirappalli International Airport, Trichy, Tamil Nadu")
                        .elevationFt(288.0).runwayHeading(270).runwayLengthFt(7999.0).build(),
                Airport.builder().icaoCode("VOML").name("Mangaluru International Airport, Bajpe, Karnataka")
                        .elevationFt(336.0).runwayHeading(240).runwayLengthFt(8038.0).build(),
                Airport.builder().icaoCode("VOBZ").name("Vijayawada International Airport, Gannavaram, Andhra Pradesh")
                        .elevationFt(82.0).runwayHeading(260).runwayLengthFt(11023.0).build(),
                Airport.builder().icaoCode("VOVZ").name("Visakhapatnam International Airport, INS Dega Enclave")
                        .elevationFt(17.0).runwayHeading(230).runwayLengthFt(10000.0).build(),
                Airport.builder().icaoCode("VOTP").name("Tirupati International Airport, Renigunta, Andhra Pradesh")
                        .elevationFt(350.0).runwayHeading(260).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VORY").name("Rajahmundry Airport, Madhurapudi, Andhra Pradesh")
                        .elevationFt(151.0).runwayHeading(230).runwayLengthFt(10383.0).build(),
                Airport.builder().icaoCode("VOCP").name("Kadapa Airport, Cuddapah, Andhra Pradesh")
                        .elevationFt(430.0).runwayHeading(290).runwayLengthFt(5640.0).build(),
                Airport.builder().icaoCode("VOKU").name("Uyyalawada Narasimha Reddy Airport, Kurnool, Andhra Pradesh")
                        .elevationFt(990.0).runwayHeading(280).runwayLengthFt(6561.0).build(),
                Airport.builder().icaoCode("VAHB").name("Hubballi Airport / Hubli Airport, Karnataka")
                        .elevationFt(2170.0).runwayHeading(260).runwayLengthFt(8530.0).build(),
                Airport.builder().icaoCode("VOBM").name("Belagavi Airport / Sambra Airport, Belgaum, Karnataka")
                        .elevationFt(2500.0).runwayHeading(260).runwayLengthFt(7545.0).build(),
                Airport.builder().icaoCode("VOGB").name("Kalaburagi Airport / Gulbarga Airport, Karnataka")
                        .elevationFt(1500.0).runwayHeading(270).runwayLengthFt(10400.0).build(),
                Airport.builder().icaoCode("VOMY").name("Mysuru Airport / Mandakalli Airport, Mysore, Karnataka")
                        .elevationFt(2342.0).runwayHeading(270).runwayLengthFt(5709.0).build(),
                Airport.builder().icaoCode("VOSV").name("Kuvempu Airport, Shivamogga / Shimoga, Karnataka")
                        .elevationFt(2020.0).runwayHeading(270).runwayLengthFt(10500.0).build(),
                Airport.builder().icaoCode("VOBR").name("Bidar Airport / Bidar Air Force Enclave, Karnataka")
                        .elevationFt(2178.0).runwayHeading(260).runwayLengthFt(8858.0).build(),
                Airport.builder().icaoCode("VOJV").name("Jindal Vijaynagar Airport, Toranagallu, Bellary, Karnataka")
                        .elevationFt(1520.0).runwayHeading(310).runwayLengthFt(5000.0).build(),
                Airport.builder().icaoCode("VOTX").name("Tuticorin Airport / Thoothukudi Airport, Tamil Nadu")
                        .elevationFt(129.0).runwayHeading(280).runwayLengthFt(4432.0).build(),
                Airport.builder().icaoCode("VOSM").name("Salem Airport, Kamalapuram, Tamil Nadu")
                        .elevationFt(1000.0).runwayHeading(220).runwayLengthFt(6000.0).build(),
                Airport.builder().icaoCode("VOPC").name("Puducherry Airport, Lawspet, Pondicherry")
                        .elevationFt(135.0).runwayHeading(250).runwayLengthFt(4921.0).build(),
                Airport.builder().icaoCode("VOBG").name("Begumpet Airport, Hyderabad, Telangana")
                        .elevationFt(1741.0).runwayHeading(270).runwayLengthFt(10500.0).build(),
                Airport.builder().icaoCode("VOMH").name("HAL Bangalore Airport, Hindustan Aeronautics Limited")
                        .elevationFt(2912.0).runwayHeading(270).runwayLengthFt(10850.0).build(),
                Airport.builder().icaoCode("VOPN").name("Sri Sathya Sai Airport, Puttaparthi, Andhra Pradesh")
                        .elevationFt(1560.0).runwayHeading(260).runwayLengthFt(7300.0).build(),

                // =========================================================================
                // 4. EASTERN & NORTH-EASTERN INDIA (Kolkata FIR / VECF)
                // =========================================================================
                Airport.builder().icaoCode("VECC").name("Netaji Subhash Chandra Bose International Airport, Kolkata")
                        .elevationFt(16.0).runwayHeading(190).runwayLengthFt(11900.0).build(),
                Airport.builder().icaoCode("VEBS").name("Biju Patnaik International Airport, Bhubaneswar, Odisha")
                        .elevationFt(138.0).runwayHeading(230).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VEPT").name("Jay Prakash Narayan Airport, Patna, Bihar")
                        .elevationFt(170.0).runwayHeading(250).runwayLengthFt(7000.0).build(),
                Airport.builder().icaoCode("VEGT").name("Lokpriya Gopinath Bordoloi International Airport, Guwahati, Assam")
                        .elevationFt(162.0).runwayHeading(20).runwayLengthFt(10200.0).build(),
                Airport.builder().icaoCode("VEBD").name("Bagdogra International Airport, Siliguri, West Bengal")
                        .elevationFt(282.0).runwayHeading(360).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VERP").name("Swami Vivekananda Airport, Raipur / Mana, Chhattisgarh")
                        .elevationFt(1040.0).runwayHeading(240).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VERC").name("Birsa Munda Airport, Ranchi, Jharkhand")
                        .elevationFt(2150.0).runwayHeading(310).runwayLengthFt(8990.0).build(),
                Airport.builder().icaoCode("VEGY").name("Gaya International Airport, Bodh Gaya, Bihar")
                        .elevationFt(380.0).runwayHeading(280).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VEAT").name("Maharaja Bir Bikram Airport, Agartala, Tripura")
                        .elevationFt(48.0).runwayHeading(360).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VEIM").name("Bir Tikendrajit International Airport, Imphal, Manipur")
                        .elevationFt(2542.0).runwayHeading(220).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VEDG").name("Kazi Nazrul Islam Airport, Durgapur / Andal, West Bengal")
                        .elevationFt(285.0).runwayHeading(320).runwayLengthFt(9186.0).build(),
                Airport.builder().icaoCode("VEJH").name("Veer Surendra Sai Airport, Jharsuguda, Odisha")
                        .elevationFt(750.0).runwayHeading(240).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VEJT").name("Jorhat Airport / Rowriah Air Force Station, Assam")
                        .elevationFt(284.0).runwayHeading(220).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VEMN").name("Dibrugarh Airport / Mohanbari Airport, Assam")
                        .elevationFt(362.0).runwayHeading(230).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VETZ").name("Tezpur Airport / Salonibari Air Force Station, Assam")
                        .elevationFt(240.0).runwayHeading(230).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VESL").name("Silchar Airport / Kumbhirgram Civil Enclave, Assam")
                        .elevationFt(352.0).runwayHeading(240).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VELR").name("Lilabari Airport, North Lakhimpur, Assam")
                        .elevationFt(330.0).runwayHeading(220).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VEMZ").name("Lengpui Airport, Aizawl, Mizoram")
                        .elevationFt(1394.0).runwayHeading(350).runwayLengthFt(8200.0).build(),
                Airport.builder().icaoCode("VEMR").name("Dimapur Airport, Nagaland")
                        .elevationFt(487.0).runwayHeading(300).runwayLengthFt(7500.0).build(),
                Airport.builder().icaoCode("VEBI").name("Shillong Airport / Umroi Airport, Barapani, Meghalaya")
                        .elevationFt(2909.0).runwayHeading(220).runwayLengthFt(6000.0).build(),
                Airport.builder().icaoCode("VEPY").name("Pakyong Airport, Gangtok, Sikkim")
                        .elevationFt(4593.0).runwayHeading(20).runwayLengthFt(5577.0).build(),
                Airport.builder().icaoCode("VEIT").name("Donyi Polo Airport, Itanagar / Hollongi, Arunachal Pradesh")
                        .elevationFt(460.0).runwayHeading(260).runwayLengthFt(7545.0).build(),
                Airport.builder().icaoCode("VEPG").name("Pasighat Airport, Arunachal Pradesh")
                        .elevationFt(515.0).runwayHeading(230).runwayLengthFt(6758.0).build(),
                Airport.builder().icaoCode("VETU").name("Tezu Airport, Lohit, Arunachal Pradesh")
                        .elevationFt(700.0).runwayHeading(230).runwayLengthFt(4921.0).build(),
                Airport.builder().icaoCode("VEDO").name("Rupsi Airport, Kokrajhar, Assam")
                        .elevationFt(131.0).runwayHeading(230).runwayLengthFt(5797.0).build(),
                Airport.builder().icaoCode("VECX").name("Cooch Behar Airport, West Bengal")
                        .elevationFt(140.0).runwayHeading(220).runwayLengthFt(3500.0).build(),
                Airport.builder().icaoCode("VEKU").name("Darbhanga Airport, Bihar")
                        .elevationFt(125.0).runwayHeading(280).runwayLengthFt(9000.0).build(),
                Airport.builder().icaoCode("VEDR").name("Deoghar Airport / Baba Baidyanath Airport, Jharkhand")
                        .elevationFt(840.0).runwayHeading(270).runwayLengthFt(8200.0).build(),
                Airport.builder().icaoCode("VEBL").name("Bilaspur Airport / Bilasa Devi Kevat Airport, Chhattisgarh")
                        .elevationFt(899.0).runwayHeading(350).runwayLengthFt(5000.0).build(),
                Airport.builder().icaoCode("VEJS").name("Sonari Airport, Jamshedpur, Jharkhand")
                        .elevationFt(479.0).runwayHeading(260).runwayLengthFt(4040.0).build(),
                Airport.builder().icaoCode("VERK").name("Rourkela Airport, Sundargarh, Odisha")
                        .elevationFt(660.0).runwayHeading(230).runwayLengthFt(5700.0).build(),
                Airport.builder().icaoCode("VEJY").name("Jeypore Airport, Koraput, Odisha")
                        .elevationFt(1950.0).runwayHeading(260).runwayLengthFt(4000.0).build(),
                Airport.builder().icaoCode("VEUK").name("Utkela Airport, Kalahandi, Odisha")
                        .elevationFt(850.0).runwayHeading(230).runwayLengthFt(3000.0).build(),

                // =========================================================================
                // 5. ISLAND TERRITORIES (Andaman & Nicobar, Lakshadweep)
                // =========================================================================
                Airport.builder().icaoCode("VOPB").name("Veer Savarkar International Airport, Port Blair, Andaman & Nicobar")
                        .elevationFt(52.0).runwayHeading(220).runwayLengthFt(10795.0).build(),
                Airport.builder().icaoCode("VOCX").name("Agatti Airport, Lakshadweep Islands")
                        .elevationFt(14.0).runwayHeading(220).runwayLengthFt(3950.0).build()
        );

        int savedCount = 0;
        int alreadyPresent = 0;

        for (Airport airport : indianAirports) {
            if (airport.getIcaoCode() != null && !airportRepository.existsByIcaoCode(airport.getIcaoCode())) {
                airportRepository.save(airport);
                savedCount++;
            } else {
                alreadyPresent++;
            }
        }

        log.info("Indian airport seeding completed: {} new airports added, {} already present in database.",
                savedCount, alreadyPresent);
    }
}
