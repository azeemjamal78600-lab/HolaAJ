package com.holabyaj.app

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Forest = Color(0xFF123B35)
private val Green = Color(0xFF168A70)
private val Cream = Color(0xFFF4F7F6)
private val Mint = Color(0xFFDDF3EA)
private val Ink = Color(0xFF182A27)




data class Lesson(
    val level: String,
    val title: String,
    val topic: String,
    val words: List<Pair<String,String>>,
    val tip: String,
    val dialogue: List<Pair<String,String>>,
    val task: String
)
data class Vocab(val es: String, val en: String, val say: String)

private data class UnitSeed(
    val title: String, val topic: String, val words: List<Pair<String,String>>,
    val grammar: String, val dialogue: List<Pair<String,String>>, val task: String
)

private val levelNames = listOf("A1 Beginner", "A2 Elementary", "B1 Intermediate", "B2 Upper-intermediate")

private val unitSeeds = listOf(
    listOf(
        UnitSeed("First greetings","Meeting someone", listOf("Hola" to "Hello","Buenos días" to "Good morning","¿Qué tal?" to "How are you?","Muy bien" to "Very well","Encantado/a" to "Pleased to meet you"),"Use tú with friends and usted in formal situations.", listOf("Hola, buenos días." to "Hello, good morning.","Buenos días. ¿Qué tal?" to "Good morning. How are you?","Muy bien, gracias. ¿Y tú?" to "Very well, thanks. And you?"),"Greet someone and ask how they are."),
        UnitSeed("Introducing yourself","Name, origin and languages", listOf("Me llamo..." to "My name is...","Soy de..." to "I am from...","Vivo en..." to "I live in...","Hablo..." to "I speak...","Mucho gusto" to "Nice to meet you"),"Use ser for identity and vivir for where you live.", listOf("¿Cómo te llamas?" to "What is your name?","Me llamo Alex. Soy de Pakistán." to "My name is Alex. I am from Pakistan.","Encantado. ¿Dónde vives?" to "Nice to meet you. Where do you live?","Vivo en España." to "I live in Spain."),"Introduce yourself in three sentences."),
        UnitSeed("Numbers, dates and time","Everyday details", listOf("¿Qué hora es?" to "What time is it?","Hoy" to "Today","Mañana" to "Tomorrow","La semana" to "The week","A las ocho" to "At eight"),"Use a las + time for appointments.", listOf("¿A qué hora abre?" to "What time does it open?","A las nueve." to "At nine.","¿Y mañana?" to "And tomorrow?","Mañana abre a las diez." to "Tomorrow it opens at ten."),"Ask and answer what time a place opens."),
        UnitSeed("At the café","Ordering politely", listOf("Quisiera..." to "I would like...","Un café con leche" to "Coffee with milk","Un vaso de agua" to "A glass of water","La cuenta" to "The bill","Para llevar" to "To take away"),"Quisiera is a polite way to order; para llevar means takeaway.", listOf("Buenos días. ¿Qué desea?" to "Good morning. What would you like?","Quisiera un café con leche, por favor." to "I would like a coffee with milk, please.","¿Algo más?" to "Anything else?","No, gracias. ¿Cuánto es?" to "No, thank you. How much is it?"),"Order a drink and ask for the price."),
        UnitSeed("Shopping basics","Prices and sizes", listOf("¿Cuánto cuesta?" to "How much is it?","Barato/a" to "Cheap","Caro/a" to "Expensive","La talla" to "The size","¿Puedo pagar con tarjeta?" to "Can I pay by card?"),"Use cuesta for one item and cuestan for plural items.", listOf("¿Cuánto cuesta esta camiseta?" to "How much is this T-shirt?","Cuesta quince euros." to "It costs fifteen euros.","¿Tiene una talla más grande?" to "Do you have a larger size?","Sí, aquí tiene." to "Yes, here you are."),"Ask for a price and another size."),
        UnitSeed("Supermarket","Finding everyday food", listOf("El pasillo" to "The aisle","La leche" to "Milk","El pan" to "Bread","Una bolsa" to "A bag","¿Dónde está...?" to "Where is...?"),"Use ¿Dónde está...? to ask where one thing is.", listOf("Perdone, ¿dónde está el pan?" to "Excuse me, where is the bread?","Está en el segundo pasillo." to "It is in the second aisle.","¿Necesita una bolsa?" to "Do you need a bag?","Sí, por favor." to "Yes, please."),"Ask a supermarket worker where an item is."),
        UnitSeed("Directions and transport","Getting around town", listOf("La parada" to "The stop","El billete" to "The ticket","A la derecha" to "To the right","Todo recto" to "Straight ahead","¿Cuánto tarda?" to "How long does it take?"),"Use tomar + transport: tomar el autobús.", listOf("¿Dónde está la parada de autobús?" to "Where is the bus stop?","Siga todo recto y gire a la izquierda." to "Go straight and turn left.","¿Este autobús va al centro?" to "Does this bus go to the centre?","Sí, tarda veinte minutos." to "Yes, it takes twenty minutes."),"Ask for a route and confirm the bus."),
        UnitSeed("At the hostel","Check-in and facilities", listOf("Tengo una reserva" to "I have a reservation","La habitación" to "The room","La llave" to "The key","La cocina" to "The kitchen","¿A qué hora...?" to "At what time...?"),"Tengo una reserva is a useful check-in phrase.", listOf("Hola, tengo una reserva." to "Hello, I have a reservation.","¿A nombre de quién?" to "Under what name?","A nombre de Alex. ¿Dónde está la cocina?" to "Under Alex. Where is the kitchen?","Está al fondo, a la derecha." to "It is at the back, on the right."),"Check in and ask where the shared kitchen is."),
        UnitSeed("Shared kitchen","Cooking and sharing space", listOf("La nevera" to "The fridge","Los platos" to "The plates","¿Está libre?" to "Is it free?","Estoy cocinando" to "I am cooking","¿Me pasas...?" to "Can you pass me...?"),"Use estar + gerundio for an action happening now.", listOf("Perdona, ¿está libre este fogón?" to "Excuse me, is this stove free?","Sí, ya he terminado." to "Yes, I have finished.","¿Me pasas la sal, por favor?" to "Can you pass me the salt, please?","Claro, aquí tienes." to "Of course, here you are."),"Ask to use a kitchen space and request an item."),
        UnitSeed("At work: first day","Simple workplace language", listOf("El horario" to "The schedule","El compañero" to "Colleague","Empezar" to "To start","Terminar" to "To finish","Necesito ayuda" to "I need help"),"Use necesitar + noun or infinitive: necesito ayuda / necesito preguntar.", listOf("Hola, soy nuevo. ¿Dónde empiezo?" to "Hello, I am new. Where do I start?","Primero, habla con tu encargado." to "First, speak with your supervisor.","¿A qué hora terminamos?" to "What time do we finish?","A las cinco." to "At five."),"Introduce yourself to a colleague and ask about your shift."),
        UnitSeed("Daily routine","Habits and frequency", listOf("Me levanto" to "I get up","Desayunar" to "To have breakfast","A menudo" to "Often","A veces" to "Sometimes","Por la noche" to "At night"),"Reflexive verbs use me/te/se: me levanto.", listOf("¿A qué hora te levantas?" to "What time do you get up?","Me levanto a las siete." to "I get up at seven.","¿Desayunas en casa?" to "Do you have breakfast at home?","Sí, normalmente." to "Yes, usually."),"Describe your weekday routine."),
        UnitSeed("Family and friends","People close to you", listOf("Mi hermano" to "My brother","Mi hermana" to "My sister","Mis padres" to "My parents","Amable" to "Kind","Llevarse bien" to "To get along"),"Use mi for one possession and mis for plural nouns.", listOf("¿Tienes hermanos?" to "Do you have siblings?","Sí, tengo una hermana." to "Yes, I have a sister.","¿Cómo es?" to "What is she like?","Es muy amable y divertida." to "She is very kind and fun."),"Talk about one person in your family."),
        UnitSeed("Health and pharmacy","Basic needs", listOf("Me duele..." to "I have pain in...","La cabeza" to "The head","La garganta" to "The throat","La farmacia" to "The pharmacy","Necesito una cita" to "I need an appointment"),"Use me duele with one body part; me duelen with plural parts.", listOf("Buenos días, ¿en qué puedo ayudarle?" to "Good morning, how can I help you?","Me duele la garganta." to "My throat hurts.","¿Desde cuándo?" to "Since when?","Desde ayer." to "Since yesterday."),"Explain a simple symptom at a pharmacy."),
        UnitSeed("Weather and clothes","Choosing what to wear", listOf("Hace frío" to "It is cold","Hace calor" to "It is hot","Está nublado" to "It is cloudy","La chaqueta" to "The jacket","Llevar" to "To wear"),"Use hace with weather: hace frío, hace calor.", listOf("¿Qué tiempo hace hoy?" to "What is the weather like today?","Hace frío y llueve." to "It is cold and raining.","Entonces llevo una chaqueta." to "Then I will wear a jacket."),"Describe today's weather and your clothes."),
        UnitSeed("Making plans","Invitations", listOf("¿Te apetece...?" to "Do you feel like...?","Quedar" to "To meet up","Esta tarde" to "This afternoon","A las seis" to "At six","Lo siento" to "I'm sorry"),"Use ¿Te apetece + infinitive? for casual invitations.", listOf("¿Te apetece tomar algo?" to "Do you feel like getting a drink?","Sí, buena idea." to "Yes, good idea.","¿Quedamos a las seis?" to "Shall we meet at six?","Perfecto. ¡Hasta luego!" to "Perfect. See you later!"),"Invite someone and agree on a time."),
        UnitSeed("At the station","Tickets and platforms", listOf("Solo ida" to "One way","Ida y vuelta" to "Return","El andén" to "The platform","Retrasado" to "Delayed","La salida" to "The departure"),"Use quisiera when buying a ticket politely.", listOf("Quisiera un billete a Madrid." to "I would like a ticket to Madrid.","¿Solo ida o ida y vuelta?" to "One way or return?","Ida y vuelta, por favor." to "Return, please.","El tren sale del andén tres." to "The train leaves from platform three."),"Buy a return ticket and ask for the platform."),
        UnitSeed("Phone and messages","Simple calls", listOf("¿Diga?" to "Hello? (phone)","¿Puedes repetir?" to "Can you repeat?","Un mensaje" to "A message","Te llamo luego" to "I'll call you later","No hay cobertura" to "There is no signal"),"Use puedes + infinitive for an informal request.", listOf("¿Diga?" to "Hello?","Hola, soy Alex. ¿Está Sara?" to "Hi, it's Alex. Is Sara there?","Ahora no está. ¿Quieres dejar un mensaje?" to "She isn't here now. Do you want to leave a message?","Sí, dile que me llame." to "Yes, tell her to call me."),"Leave a short phone message."),
        UnitSeed("Home and rent","Accommodation", listOf("El alquiler" to "The rent","Los gastos" to "The bills","Amueblado" to "Furnished","Compartir piso" to "To share a flat","¿Está incluido?" to "Is it included?"),"Use estar incluido/a to ask whether something is included.", listOf("¿Cuánto cuesta el alquiler?" to "How much is the rent?","Son seiscientos euros al mes." to "It is six hundred euros per month.","¿Los gastos están incluidos?" to "Are bills included?","Sí, excepto internet." to "Yes, except internet."),"Ask about rent and included bills."),
        UnitSeed("Solving a small problem","Repairs and help", listOf("No funciona" to "It doesn't work","Está roto/a" to "It is broken","El grifo" to "The tap","Avisar" to "To notify","¿Puede ayudarme?" to "Can you help me?"),"Use no funciona for a device or system that does not work.", listOf("Perdone, la ducha no funciona." to "Excuse me, the shower doesn't work.","Lo siento. Voy a avisar al encargado." to "Sorry. I will notify the manager.","Muchas gracias." to "Thank you very much."),"Report a problem politely."),
        UnitSeed("Review: a full day","Combine everyday situations", listOf("Primero" to "First","Después" to "Afterwards","Luego" to "Then","Por último" to "Finally","¿Me puede indicar...?" to "Can you tell me...?"),"Use sequencing words to make your story clear.", listOf("Primero voy al trabajo." to "First I go to work.","Después compro comida." to "Afterwards I buy food.","Luego vuelvo al alojamiento." to "Then I return to my accommodation.","Por último, descanso." to "Finally, I rest."),"Describe four things you do in one day.")
    ),
    listOf(
        UnitSeed("Talking about yesterday","Past events", listOf("Ayer" to "Yesterday","Fui" to "I went","Compré" to "I bought","Hice" to "I did/made","Luego" to "Then"),"Use the pretérito indefinido for completed past events.", listOf("¿Qué hiciste ayer?" to "What did you do yesterday?","Fui al centro y compré comida." to "I went downtown and bought food.","¿Y después?" to "And afterwards?","Volví a casa." to "I returned home."),"Tell someone three things you did yesterday."),
        UnitSeed("Describing experiences","Life experiences", listOf("He estado" to "I have been","Nunca" to "Never","Alguna vez" to "Ever","Ya" to "Already","Todavía no" to "Not yet"),"Use haber + participle for experiences connected to the present.", listOf("¿Has estado en Sevilla?" to "Have you been to Seville?","No, todavía no." to "No, not yet.","¿Has probado la paella?" to "Have you tried paella?","Sí, una vez." to "Yes, once."),"Ask and answer about two experiences."),
        UnitSeed("Making appointments","Schedules and availability", listOf("Tengo disponibilidad" to "I am available","Cambiar la cita" to "Change the appointment","Quedar para" to "Arrange to meet for","Me viene bien" to "That works for me","A última hora" to "At the last minute"),"Use me viene bien to say a proposed time suits you.", listOf("Quisiera cambiar mi cita." to "I would like to change my appointment.","¿Le viene bien el jueves?" to "Does Thursday work for you?","Sí, por la tarde." to "Yes, in the afternoon.","Perfecto, a las cuatro." to "Perfect, at four."),"Reschedule an appointment."),
        UnitSeed("At the doctor","Explaining symptoms", listOf("Desde hace dos días" to "For two days","Me encuentro mal" to "I feel unwell","La fiebre" to "Fever","La receta" to "Prescription","Tomar este medicamento" to "Take this medicine"),"Use desde hace + duration to say how long something has been happening.", listOf("¿Qué le pasa?" to "What is wrong?","Me encuentro mal desde hace dos días." to "I have felt unwell for two days.","¿Tiene fiebre?" to "Do you have a fever?","Sí, un poco." to "Yes, a little."),"Explain how long you have had a symptom."),
        UnitSeed("Work shifts and requests","Workplace communication", listOf("El turno" to "The shift","Cambiar" to "To change","El descanso" to "The break","El encargado" to "The supervisor","¿Sería posible...?" to "Would it be possible...?"),"Use conditional sería to make a polite request.", listOf("¿Sería posible cambiar mi turno?" to "Would it be possible to change my shift?","¿Qué día necesitas?" to "Which day do you need?","El viernes, si puede ser." to "Friday, if possible.","Voy a consultarlo." to "I will check it."),"Ask a supervisor to change a shift."),
        UnitSeed("Renting a room","Viewing accommodation", listOf("La fianza" to "The deposit","El contrato" to "The contract","Compartido" to "Shared","La habitación exterior" to "Room facing outside","Las condiciones" to "The conditions"),"Use hay que + infinitive for general requirements.", listOf("¿Cuánto es la fianza?" to "How much is the deposit?","Es un mes de alquiler." to "It is one month's rent.","¿Hay que firmar un contrato?" to "Do we have to sign a contract?","Sí, antes de entrar." to "Yes, before moving in."),"Ask about a room, deposit and contract."),
        UnitSeed("Returns and complaints","Customer service", listOf("Devolver" to "To return","El recibo" to "The receipt","Defectuoso" to "Faulty","Quisiera reclamar" to "I would like to make a complaint","La devolución" to "The refund"),"Use quisiera + infinitive to sound polite and formal.", listOf("Quisiera devolver este producto." to "I would like to return this product.","¿Tiene el recibo?" to "Do you have the receipt?","Sí, pero el producto está defectuoso." to "Yes, but the product is faulty.","De acuerdo, podemos hacer la devolución." to "All right, we can issue a refund."),"Explain a faulty purchase and request a return."),
        UnitSeed("Travel disruptions","Delays and alternatives", listOf("Cancelado" to "Cancelled","El retraso" to "The delay","La conexión" to "The connection","Perder el tren" to "Miss the train","Una alternativa" to "An alternative"),"Use se ha cancelado for a recent cancellation.", listOf("¿Por qué se ha cancelado el tren?" to "Why has the train been cancelled?","Hay una avería." to "There is a technical fault.","¿Hay otro tren?" to "Is there another train?","Sí, sale dentro de una hora." to "Yes, it leaves in an hour."),"Ask staff for an alternative after a cancellation."),
        UnitSeed("Talking to neighbours","Polite requests", listOf("El ruido" to "The noise","Molestar" to "To bother","Bajar el volumen" to "Turn the volume down","Agradecer" to "To appreciate","Disculpe" to "Excuse me"),"Use podría + infinitive for polite requests.", listOf("Disculpe, ¿podría bajar el volumen?" to "Excuse me, could you turn the volume down?","Claro, lo siento." to "Of course, sorry.","Se lo agradezco." to "I appreciate it.","No hay problema." to "No problem."),"Make a polite request to a neighbour."),
        UnitSeed("Food preferences","Ordering and dietary needs", listOf("Sin gluten" to "Gluten-free","Sin carne" to "Without meat","Los ingredientes" to "The ingredients","Tener alergia a" to "To be allergic to","Recomendar" to "To recommend"),"Use sin + noun to say without; explain allergies clearly.", listOf("¿Este plato lleva frutos secos?" to "Does this dish contain nuts?","No, pero lleva leche." to "No, but it contains milk.","Soy alérgico/a a los frutos secos." to "I am allergic to nuts.","Se lo digo a la cocina." to "I'll tell the kitchen."),"Explain a dietary need at a restaurant."),
        UnitSeed("Comparing options","Choosing products", listOf("Más barato que" to "Cheaper than","Tan cómodo como" to "As comfortable as","El mejor" to "The best","La calidad" to "The quality","Depende de" to "It depends on"),"Use más/menos + adjective + que for comparisons.", listOf("¿Cuál prefieres?" to "Which do you prefer?","Este es más barato, pero el otro es mejor." to "This one is cheaper, but the other is better.","¿Y cuál dura más?" to "And which lasts longer?","Creo que este." to "I think this one."),"Compare two options and explain your choice."),
        UnitSeed("Explaining a mistake","Clarifying information", listOf("Me he equivocado" to "I made a mistake","Quería decir" to "I meant","En realidad" to "Actually","Aclarar" to "To clarify","Perdona la confusión" to "Sorry for the confusion"),"Use quería decir to correct what you meant.", listOf("Has reservado para el martes." to "You booked for Tuesday.","Perdona, me he equivocado." to "Sorry, I made a mistake.","Quería decir el jueves." to "I meant Thursday.","No pasa nada, lo cambio." to "No problem, I'll change it."),"Correct a booking politely."),
        UnitSeed("Describing a place","Town and facilities", listOf("Hay bastante..." to "There is quite a lot of...","El barrio" to "The neighbourhood","Tranquilo" to "Quiet","Bien comunicado" to "Well connected","Las instalaciones" to "The facilities"),"Use hay to describe what exists in a place.", listOf("¿Cómo es tu barrio?" to "What is your neighbourhood like?","Es tranquilo y está bien comunicado." to "It is quiet and well connected.","¿Hay tiendas cerca?" to "Are there shops nearby?","Sí, hay varias." to "Yes, there are several."),"Describe your neighbourhood."),
        UnitSeed("Future plans","Intentions and arrangements", listOf("Voy a solicitar" to "I am going to apply","Dentro de poco" to "Soon","El año que viene" to "Next year","Tengo pensado" to "I am planning","Ojalá" to "Hopefully"),"Use ir a + infinitive for plans and intentions.", listOf("¿Qué vas a hacer el año que viene?" to "What are you going to do next year?","Voy a estudiar y buscar trabajo." to "I am going to study and look for work.","¿Tienes pensado mudarte?" to "Are you planning to move?","Quizá, todavía no lo sé." to "Maybe, I don't know yet."),"Explain one plan and one possibility."),
        UnitSeed("Giving advice","Suggestions", listOf("Deberías" to "You should","Te recomiendo" to "I recommend","En tu lugar" to "If I were you","Lo mejor sería" to "The best thing would be","Tener cuidado" to "Be careful"),"Use deberías + infinitive to give advice.", listOf("Estoy buscando piso." to "I am looking for a flat.","En tu lugar, miraría varias zonas." to "If I were you, I would look at several areas.","Te recomiendo comparar precios." to "I recommend comparing prices.","Gracias, lo haré." to "Thanks, I will."),"Give two pieces of advice."),
        UnitSeed("Handling a disagreement","Calm discussion", listOf("No estoy de acuerdo" to "I disagree","Entiendo tu punto" to "I see your point","Sin embargo" to "However","Quizá tengas razón" to "Maybe you are right","Llegar a un acuerdo" to "Reach an agreement"),"Use aunque to introduce a contrast or concession.", listOf("Creo que es demasiado caro." to "I think it is too expensive.","Entiendo tu punto, aunque la calidad es buena." to "I see your point, although the quality is good.","Podemos buscar otra opción." to "We can look for another option.","Sí, lleguemos a un acuerdo." to "Yes, let's reach an agreement."),"Disagree politely and suggest a compromise."),
        UnitSeed("Review: solve an everyday issue","Integrated A2 conversation", listOf("Primero tendría que..." to "First I would have to...","El problema es que..." to "The problem is that...","¿Qué me aconseja?" to "What do you advise?","De momento" to "For now","Solucionarlo" to "To solve it"),"Combine past, present and future forms to explain a problem.", listOf("Tengo un problema con la reserva." to "I have a problem with the reservation.","¿Qué ha pasado?" to "What happened?","La fecha está mal. ¿Qué me aconseja?" to "The date is wrong. What do you advise?","Podemos cambiarla ahora." to "We can change it now."),"Explain a problem, its cause and a solution.")

        UnitSeed("Ask for help in an office","Public services", listOf("El formulario" to "The form","Rellenar" to "To fill in","La ventanilla" to "The service desk","La documentación" to "The documents","Pedir cita previa" to "Book an appointment"),"Use necesitaría and podría to keep requests polite.", listOf("Buenos días, necesito hacer este trámite." to "Good morning, I need to complete this procedure.","Tiene que rellenar este formulario." to "You have to fill in this form.","¿Podría ayudarme con esta parte?" to "Could you help me with this part?","Claro, por supuesto." to "Of course."),"Ask an office worker for help with a form."),
        UnitSeed("Make a reservation","Restaurants and bookings", listOf("Reservar una mesa" to "Book a table","Para cuántas personas" to "For how many people","A nombre de" to "Under the name of","En la terraza" to "On the terrace","Cancelar" to "To cancel"),"Use quisiera reservar to make a polite booking.", listOf("Quisiera reservar una mesa." to "I would like to book a table.","¿Para cuántas personas?" to "For how many people?","Para dos, a las ocho." to "For two, at eight.","Perfecto, ¿a nombre de quién?" to "Perfect, under what name?"),"Book a table and confirm the details."),
        UnitSeed("Explain a difficulty clearly","Everyday problem solving", listOf("Me resulta difícil" to "I find it difficult","No estoy seguro/a" to "I am not sure","¿Podría explicarlo?" to "Could you explain it?","De otra manera" to "In another way","Ahora lo entiendo" to "Now I understand"),"Use me resulta + adjective to describe how something feels.", listOf("¿Has entendido las instrucciones?" to "Did you understand the instructions?","No del todo. Me resulta difícil." to "Not completely. I find it difficult.","¿Podría explicarlo de otra manera?" to "Could you explain it another way?","Claro. ¿Ahora lo entiendes?" to "Of course. Do you understand now?"),"Ask someone to explain something differently.")
    ),
    listOf(
        UnitSeed("Tell a clear story","Narrating events", listOf("Al principio" to "At first","De repente" to "Suddenly","Mientras tanto" to "Meanwhile","Al final" to "In the end","Darse cuenta" to "To realise"),"Combine imperfect background with preterite events.", listOf("¿Qué ocurrió?" to "What happened?","Al principio todo parecía normal." to "At first everything seemed normal.","De repente, se fue la luz." to "Suddenly, the power went out.","Al final encontramos una solución." to "In the end we found a solution."),"Tell a short story with a beginning, turning point and ending."),
        UnitSeed("Explain your opinion","Reasons and examples", listOf("Desde mi punto de vista" to "From my point of view","Ya que" to "Since/because","Por ejemplo" to "For example","Estoy convencido/a" to "I am convinced","En cambio" to "On the other hand"),"Support an opinion with a reason and a concrete example.", listOf("¿Prefieres vivir en una ciudad?" to "Do you prefer living in a city?","Desde mi punto de vista, es más práctico." to "From my point of view, it is more practical.","¿Por qué?" to "Why?","Ya que hay más transporte y oportunidades." to "Because there is more transport and more opportunities."),"Give an opinion and defend it with two reasons."),
        UnitSeed("Job interview","Experience and strengths", listOf("La experiencia laboral" to "Work experience","Responsable" to "Responsible","Aprender rápido" to "Learn quickly","El puesto" to "The position","Disponibilidad" to "Availability"),"Use he trabajado / he aprendido to describe experience.", listOf("Hábleme de su experiencia." to "Tell me about your experience.","He trabajado en atención al cliente." to "I have worked in customer service.","¿Cuáles son sus puntos fuertes?" to "What are your strengths?","Soy responsable y aprendo rápido." to "I am responsible and learn quickly."),"Answer three common interview questions."),
        UnitSeed("Workplace problem-solving","Explain and propose", listOf("La incidencia" to "The issue","Resolver" to "To solve","Proponer" to "To propose","La prioridad" to "The priority","Hacerse cargo" to "To take charge"),"Use conditional forms to make suggestions tactfully.", listOf("Tenemos un retraso con el pedido." to "We have a delay with the order.","Podríamos avisar al cliente." to "We could notify the customer.","Me parece razonable." to "That seems reasonable.","Me encargo de hacerlo." to "I'll take care of it."),"Explain a work issue and propose a practical solution."),
        UnitSeed("Rent and paperwork","Administrative conversations", listOf("Acreditar" to "To prove","El justificante" to "The proof/document","La solicitud" to "The application","El plazo" to "The deadline","Presentar documentación" to "Submit documents"),"Use necesitaría / podría to ask for information politely.", listOf("¿Qué documentación necesito presentar?" to "What documents do I need to submit?","Necesitaría un justificante de domicilio." to "You would need proof of address.","¿Cuál es el plazo?" to "What is the deadline?","Tiene hasta final de mes." to "You have until the end of the month."),"Ask an office about requirements and deadlines."),
        UnitSeed("Discuss a news story","Summarising information", listOf("Según el artículo" to "According to the article","La noticia" to "The news item","Afirmar" to "To state","La consecuencia" to "The consequence","Destacar" to "To highlight"),"Use reported speech to summarise what someone said.", listOf("¿De qué trata la noticia?" to "What is the news about?","Trata de una nueva medida." to "It is about a new measure.","¿Qué consecuencias podría tener?" to "What consequences could it have?","Según el artículo, afectaría al transporte." to "According to the article, it would affect transport."),"Summarise a short news item and its possible impact."),
        UnitSeed("Travel complaint","Explain a disrupted journey", listOf("La compensación" to "Compensation","Presentar una queja" to "Make a complaint","El trayecto" to "The journey","La pérdida" to "The loss","Solicitar" to "To request"),"Use the subjunctive after certain requests: solicito que revisen...", listOf("Quisiera presentar una reclamación." to "I would like to make a complaint.","¿Qué ocurrió exactamente?" to "What exactly happened?","El tren llegó con tres horas de retraso." to "The train arrived three hours late.","Solicito que revisen mi caso." to "I request that you review my case."),"Make a clear complaint and state what outcome you want."),
        UnitSeed("Health appointment in detail","Explain history and impact", listOf("Los síntomas" to "The symptoms","Empeorar" to "To get worse","Me preocupa que..." to "I am concerned that...","El tratamiento" to "The treatment","Seguir las indicaciones" to "Follow instructions"),"Use me preocupa que + subjunctive for concerns.", listOf("¿Desde cuándo tiene estos síntomas?" to "Since when have you had these symptoms?","Desde hace una semana y han empeorado." to "For a week and they have worsened.","Me preocupa que afecten a mi trabajo." to "I am concerned they affect my work.","Vamos a valorar el tratamiento." to "We will assess the treatment."),"Describe duration, change and impact of a health concern."),
        UnitSeed("Debate everyday choices","Agreeing and disagreeing", listOf("Estoy a favor de" to "I am in favour of","Me opongo a" to "I oppose","Por un lado" to "On one hand","Aun así" to "Even so","La ventaja" to "The advantage"),"Structure a balanced response with por un lado / por otro lado.", listOf("¿Es mejor vivir solo?" to "Is it better to live alone?","Por un lado, tienes independencia." to "On one hand, you have independence.","Aun así, compartir reduce gastos." to "Even so, sharing reduces costs.","Depende de las circunstancias." to "It depends on the circumstances."),"Present both sides before giving your conclusion."),
        UnitSeed("Making a formal request","Professional tone", listOf("Me dirijo a usted" to "I am writing to you","Solicitar información" to "Request information","Agradecería que" to "I would appreciate it if","Quedo a la espera" to "I look forward to","Atentamente" to "Sincerely"),"Use agradecería que + imperfect subjunctive for formal requests.", listOf("Buenos días. Me dirijo a usted para solicitar información." to "Good morning. I am writing to request information.","¿Sobre qué trámite?" to "Regarding which procedure?","Agradecería que me indicara los pasos." to "I would appreciate it if you could tell me the steps.","Se lo enviaremos por correo." to "We will send it by email."),"Make a formal request by phone or email."),
        UnitSeed("Explain a misunderstanding","Clarification and repair", listOf("Hubo un malentendido" to "There was a misunderstanding","No era mi intención" to "It was not my intention","Interpretar" to "To interpret","Aclararlo" to "Clarify it","Lamento" to "I regret"),"Use no era mi intención to explain intent without blaming.", listOf("Me molestó tu comentario." to "Your comment upset me.","Lamento que lo interpretaras así." to "I am sorry you interpreted it that way.","No era mi intención ofenderte." to "I did not intend to offend you.","Gracias por aclararlo." to "Thanks for clarifying."),"Repair a misunderstanding respectfully."),
        UnitSeed("Plans that changed","Unexpected events", listOf("Al final no pude" to "In the end I couldn't","Surgió un imprevisto" to "Something unexpected came up","Aplazar" to "To postpone","Reorganizar" to "To reorganise","En cuanto pueda" to "As soon as I can"),"Use cuando + subjunctive for future time references.", listOf("¿Por qué no viniste?" to "Why didn't you come?","Surgió un imprevisto y no pude avisarte." to "Something unexpected came up and I couldn't let you know.","No pasa nada. ¿Lo aplazamos?" to "No problem. Shall we postpone it?","Sí, te llamo en cuanto pueda." to "Yes, I'll call you as soon as I can."),"Explain a change of plans and rearrange a meeting."),
        UnitSeed("Describe a process","Instructions and sequence", listOf("En primer lugar" to "Firstly","A continuación" to "Next","Asegurarse de" to "Make sure","El siguiente paso" to "The next step","Por último" to "Lastly"),"Use infinitive instructions or impersonal se for procedures.", listOf("¿Cómo se solicita la tarjeta?" to "How do you apply for the card?","En primer lugar, se rellena el formulario." to "First, the form is filled in.","A continuación, se entrega la documentación." to "Next, the documents are submitted.","Por último, se espera la confirmación." to "Finally, you wait for confirmation."),"Explain a process in clear steps."),
        UnitSeed("Customer service by phone","Resolve a complex issue", listOf("Le llamo en relación con" to "I am calling regarding","El número de referencia" to "The reference number","Comprobar" to "To check","Quedar registrado" to "To be recorded","Solucionar" to "To resolve"),"Use le llamo en relación con to introduce a formal call.", listOf("Le llamo en relación con mi pedido." to "I am calling regarding my order.","¿Me facilita el número de referencia?" to "Can you give me the reference number?","Quisiera comprobar el estado de la entrega." to "I would like to check the delivery status.","Voy a revisar el expediente." to "I will review the case."),"Call customer service and request an update."),
        UnitSeed("Give a short presentation","Organising a talk", listOf("El objetivo principal" to "The main objective","Conviene señalar" to "It is worth pointing out","En resumen" to "In summary","Por último" to "Finally","La propuesta" to "The proposal"),"Signpost your talk so listeners can follow the structure.", listOf("El objetivo principal es mejorar la comunicación." to "The main objective is to improve communication.","Conviene señalar dos aspectos." to "It is worth pointing out two aspects.","Por último, presento una propuesta." to "Lastly, I present a proposal.","En resumen, necesitamos un plan claro." to "In summary, we need a clear plan."),"Give a one-minute structured update."),
        UnitSeed("Discuss learning and goals","Reflection", listOf("He mejorado" to "I have improved","Me cuesta" to "I find it difficult","Me he propuesto" to "I have set myself the goal","La constancia" to "Consistency","A largo plazo" to "In the long term"),"Use me cuesta + infinitive to describe a difficulty.", listOf("¿Qué aspecto quieres mejorar?" to "What aspect do you want to improve?","Me cuesta hablar con fluidez." to "I find it difficult to speak fluently.","Me he propuesto practicar a diario." to "I have set myself the goal of practising daily.","La constancia es importante." to "Consistency is important."),"Describe a goal, a difficulty and your plan."),
        UnitSeed("Give constructive feedback","Team communication", listOf("Una sugerencia" to "A suggestion","Valorar" to "To value","Un aspecto mejorable" to "An area to improve","De manera constructiva" to "Constructively","Reconocer el esfuerzo" to "Acknowledge the effort"),"Use softeners such as quizá, podrías and me parece que.", listOf("¿Puedo darte una sugerencia?" to "Can I give you a suggestion?","Claro, adelante." to "Of course, go ahead.","El resultado es bueno; quizá podrías mejorar la organización." to "The result is good; perhaps you could improve the organisation.","Gracias por decírmelo de manera constructiva." to "Thanks for telling me constructively."),"Give feedback that is clear, specific and respectful."),
        UnitSeed("Discuss a local community issue","Community life", listOf("La convivencia" to "Living together","El vecindario" to "The neighbourhood","La propuesta vecinal" to "Neighbourhood proposal","Participar" to "To participate","Llegar a un consenso" to "Reach a consensus"),"Use proposals with sería conveniente que + subjunctive.", listOf("¿Qué se podría mejorar en el barrio?" to "What could be improved in the neighbourhood?","Sería conveniente que hubiera más iluminación." to "It would be advisable to have more lighting.","¿Podemos organizar una reunión?" to "Can we organise a meeting?","Sí, así podríamos llegar a un consenso." to "Yes, that way we could reach a consensus."),"Suggest a community improvement and invite participation."),
        UnitSeed("Review: independent conversation","Integrated B1 speaking", listOf("En mi experiencia" to "In my experience","Lo que quiero decir" to "What I mean","A pesar de" to "Despite","Por consiguiente" to "Consequently","En definitiva" to "Ultimately"),"Link ideas, give examples and repair communication when needed.", listOf("¿Qué cambiarías de tu ciudad?" to "What would you change about your city?","En mi experiencia, el transporte podría mejorar." to "In my experience, transport could improve.","¿Qué propones?" to "What do you suggest?","En definitiva, invertiría en más conexiones." to "Ultimately, I would invest in more connections."),"Hold a short independent conversation and support your view.")

        UnitSeed("Explain a change of policy","Workplace discussion", listOf("Entrar en vigor" to "To come into force","La modificación" to "The change","Afectar a" to "To affect","Adaptarse a" to "To adapt to","Con antelación" to "In advance"),"Use passive and impersonal constructions to explain policy changes.", listOf("La nueva norma entra en vigor el lunes." to "The new rule comes into force on Monday.","¿A quién afecta?" to "Who does it affect?","A todo el equipo, por lo que debemos adaptarnos." to "The whole team, so we must adapt.","Habría sido mejor avisar con antelación." to "It would have been better to give notice in advance."),"Explain a change and discuss its impact.")    ),
    listOf(
        UnitSeed("Nuanced opinions","Qualified arguments", listOf("Hasta cierto punto" to "To a certain extent","No obstante" to "Nevertheless","Cabe destacar" to "It is worth noting","La perspectiva" to "The perspective","Matizar" to "To qualify"),"Qualify claims rather than presenting every opinion as absolute.", listOf("¿La tecnología mejora la vida?" to "Does technology improve life?","Hasta cierto punto, aunque depende del uso." to "To a certain extent, although it depends on its use.","Cabe destacar que también plantea riesgos." to "It is worth noting that it also raises risks.","Estoy de acuerdo, no obstante hay beneficios." to "I agree; nevertheless, there are benefits."),"Give a balanced argument with a qualification."),
        UnitSeed("Negotiating an agreement","Professional negotiation", listOf("Llegar a un término medio" to "Reach a middle ground","Las condiciones" to "The conditions","Plantear" to "To put forward","Ceder" to "To concede","Acordar" to "To agree"),"Use conditional and subjunctive forms to negotiate tactfully.", listOf("Necesitamos revisar las condiciones." to "We need to review the conditions.","Estaría dispuesto a aceptar si ajustamos el plazo." to "I would be willing to accept if we adjust the deadline.","Podríamos llegar a un término medio." to "We could reach a middle ground.","De acuerdo, dejémoslo por escrito." to "Agreed, let's put it in writing."),"Negotiate one condition and reach a compromise."),
        UnitSeed("Formal complaint","Structured formal register", listOf("Presentar una reclamación formal" to "Submit a formal complaint","El perjuicio" to "The damage/loss","Solicito que se investigue" to "I request that it be investigated","Adjuntar" to "To attach","A la mayor brevedad" to "As soon as possible"),"Use formal register and subjunctive after requests.", listOf("Deseo presentar una reclamación formal." to "I wish to submit a formal complaint.","¿Podría explicar el perjuicio ocasionado?" to "Could you explain the loss caused?","Adjunto los justificantes y solicito que se investigue." to "I attach the evidence and request an investigation.","Le confirmaremos la resolución por escrito." to "We will confirm the decision in writing."),"Make a formal complaint with evidence and a requested outcome."),
        UnitSeed("Lead a meeting","Chairing and turn-taking", listOf("Ceder la palabra" to "Give the floor","Retomar el tema" to "Return to the topic","El orden del día" to "The agenda","Quedar pendiente" to "Remain pending","Concretar" to "To specify"),"Use discourse markers to manage turns and summarise decisions.", listOf("Pasemos al siguiente punto del orden del día." to "Let's move to the next agenda item.","Quisiera añadir algo." to "I would like to add something.","Adelante, tiene la palabra." to "Go ahead, you have the floor.","Dejamos este asunto pendiente." to "We will leave this matter pending."),"Open a meeting, invite input and summarise an action."),
        UnitSeed("Discuss complex problems","Cause and consequence", listOf("La raíz del problema" to "The root of the problem","Desencadenar" to "To trigger","A largo plazo" to "In the long term","Abordar" to "To address","Mitigar" to "To mitigate"),"Distinguish causes, consequences and proposed measures.", listOf("¿Cuál es la raíz del problema?" to "What is the root of the problem?","La falta de coordinación desencadenó la situación." to "The lack of coordination triggered the situation.","¿Cómo podríamos mitigarlo?" to "How could we mitigate it?","Habría que establecer un proceso común." to "We would need to establish a shared process."),"Analyse a problem and propose a long-term response."),
        UnitSeed("Handle an interview","Detailed professional answers", listOf("Asumir responsabilidades" to "Take responsibility","Un reto" to "A challenge","Aportar valor" to "Add value","Gestionar prioridades" to "Manage priorities","Un logro" to "An achievement"),"Structure answers with context, action and result.", listOf("Hábleme de un reto profesional." to "Tell me about a professional challenge.","Tuve que reorganizar las tareas del equipo." to "I had to reorganise the team's tasks.","¿Qué resultado obtuvo?" to "What result did you achieve?","Reducimos los retrasos y mejoró la coordinación." to "We reduced delays and coordination improved."),"Give a detailed example of a challenge and result."),
        UnitSeed("Media and bias","Critical evaluation", listOf("La fuente" to "The source","La fiabilidad" to "Reliability","Sesgado/a" to "Biased","Contrastar datos" to "Cross-check data","La cobertura mediática" to "Media coverage"),"Use cautious language when evidence is incomplete.", listOf("¿Te parece fiable esta noticia?" to "Does this news story seem reliable?","No estoy del todo convencido." to "I am not entirely convinced.","Habría que contrastar la fuente." to "The source would need to be cross-checked.","La cobertura parece algo sesgada." to "The coverage seems somewhat biased."),"Evaluate a claim and explain what evidence is missing."),
        UnitSeed("Express uncertainty","Cautious language", listOf("Es probable que" to "It is likely that","No descartaría" to "I wouldn't rule out","A falta de datos" to "In the absence of data","Aparentemente" to "Apparently","Cabe la posibilidad" to "There is a possibility"),"Use subjunctive after expressions of probability and uncertainty where required.", listOf("¿Crees que cambiará la situación?" to "Do you think the situation will change?","Es probable que mejore, aunque no hay garantías." to "It is likely to improve, although there are no guarantees.","¿Descartarías otra opción?" to "Would you rule out another option?","No la descartaría a falta de más datos." to "I wouldn't rule it out without more data."),"Express a cautious prediction without overstating certainty."),
        UnitSeed("Persuade with evidence","Building a case", listOf("Los datos indican" to "The data indicate","La evidencia apunta a" to "The evidence points to","Conviene tener en cuenta" to "It is worth bearing in mind","Rebatir" to "To refute","Respaldar" to "To support"),"Separate evidence from interpretation and conclusion.", listOf("¿Por qué apoyas esta propuesta?" to "Why do you support this proposal?","Los datos indican que reduciría los costes." to "The data indicate it would reduce costs.","¿Y qué ocurre con la calidad?" to "And what about quality?","La evidencia apunta a que se mantendría." to "The evidence suggests it would be maintained."),"Persuade a listener using evidence and answer an objection."),
        UnitSeed("Resolve a serious misunderstanding","Diplomatic language", listOf("Lamento que se haya entendido" to "I regret that it was understood","No quisiera dar a entender" to "I would not want to imply","Reconocer" to "To acknowledge","Reformular" to "To rephrase","Evitar malentendidos" to "Avoid misunderstandings"),"Use diplomatic phrasing to acknowledge impact and clarify intent.", listOf("Tu mensaje sonó bastante brusco." to "Your message sounded quite abrupt.","Lamento que se haya entendido así." to "I regret that it came across that way.","No quisiera dar a entender que rechazo la propuesta." to "I would not want to imply that I reject the proposal.","Gracias por reformularlo." to "Thanks for rephrasing it."),"Acknowledge impact, clarify intent and move forward."),
        UnitSeed("Discuss social issues","Abstract discussion", listOf("La desigualdad" to "Inequality","La vivienda asequible" to "Affordable housing","El acceso a" to "Access to","La medida" to "The measure","Tener repercusiones" to "Have repercussions"),"Use impersonal expressions to discuss issues objectively.", listOf("¿Qué medida sería más eficaz?" to "Which measure would be most effective?","Habría que facilitar el acceso a la vivienda." to "Access to housing would need to be made easier.","¿Tendría repercusiones económicas?" to "Would it have economic consequences?","Sí, por eso convendría aplicarla gradualmente." to "Yes, so it would be advisable to introduce it gradually."),"Discuss a social issue, possible measure and trade-off."),
        UnitSeed("Explain cultural differences","Comparisons without stereotypes", listOf("La costumbre" to "The custom","Dar por hecho" to "To take for granted","La adaptación" to "The adjustment","El contexto" to "The context","Puede variar" to "It can vary"),"Use qualifiers and avoid generalising about groups.", listOf("¿Te costó adaptarte?" to "Was it difficult to adapt?","Algunas costumbres eran distintas." to "Some customs were different.","¿Como cuáles?" to "Such as what?","Depende mucho del contexto y de cada persona." to "It depends a lot on the context and each person."),"Describe a cultural difference carefully and respectfully."),
        UnitSeed("Formal presentation Q&A","Handle follow-up questions", listOf("En cuanto a" to "As for","Permítame aclarar" to "Allow me to clarify","La cuestión clave" to "The key issue","Como he mencionado" to "As I mentioned","Agradezco la pregunta" to "Thank you for the question"),"Paraphrase questions and answer directly before adding detail.", listOf("¿Cómo se financiaría la propuesta?" to "How would the proposal be funded?","Agradezco la pregunta. Se financiaría por fases." to "Thank you for the question. It would be funded in phases.","¿Y cuál sería el primer paso?" to "And what would be the first step?","Como he mencionado, empezaríamos con un proyecto piloto." to "As I mentioned, we would start with a pilot project."),"Answer two challenging questions after a short presentation."),
        UnitSeed("Write and discuss a proposal","Recommendations", listOf("La viabilidad" to "Feasibility","Los recursos necesarios" to "The required resources","Poner en marcha" to "To launch","El plazo de ejecución" to "The implementation timeline","Evaluar resultados" to "Evaluate results"),"Frame proposals with objectives, resources, risks and evaluation.", listOf("¿Cuál es tu propuesta?" to "What is your proposal?","Poner en marcha una prueba de tres meses." to "Launch a three-month trial.","¿Cómo evaluaríamos los resultados?" to "How would we evaluate the results?","Con indicadores claros y una revisión mensual." to "With clear indicators and a monthly review."),"Present a proposal and explain how success will be measured."),
        UnitSeed("Negotiate a service issue","Firm but courteous", listOf("El incumplimiento" to "The failure to comply","La compensación adecuada" to "Appropriate compensation","Según lo acordado" to "As agreed","Revisar los términos" to "Review the terms","Una solución razonable" to "A reasonable solution"),"Be firm about facts while remaining courteous in tone.", listOf("Según lo acordado, la entrega era hoy." to "As agreed, delivery was due today.","Entendemos el inconveniente." to "We understand the inconvenience.","Necesitamos una solución razonable." to "We need a reasonable solution.","Podemos ofrecer una compensación." to "We can offer compensation."),"State an unmet agreement and negotiate a remedy."),
        UnitSeed("Talk about hypothetical situations","Complex conditionals", listOf("Si hubiera sabido" to "If I had known","De haberlo previsto" to "Had I foreseen it","Habría optado por" to "I would have chosen","De lo contrario" to "Otherwise","Siempre que" to "Provided that"),"Use si + pluperfect subjunctive with conditional perfect for unreal past situations.", listOf("¿Habrías aceptado el trabajo?" to "Would you have accepted the job?","Si hubiera sabido el horario, lo habría considerado." to "If I had known the schedule, I would have considered it.","¿Y ahora?" to "And now?","Siempre que cambien las condiciones, podría aceptarlo." to "Provided the conditions change, I could accept it."),"Discuss an unreal past and a possible future condition."),
        UnitSeed("Summarise a long discussion","Synthesis", listOf("En líneas generales" to "Broadly speaking","Se ha puesto de manifiesto" to "It has become clear","Las posturas coinciden" to "The positions coincide","La discrepancia" to "The disagreement","La conclusión provisional" to "The provisional conclusion"),"Synthesize several viewpoints without repeating every detail.", listOf("¿Puedes resumir lo acordado?" to "Can you summarise what was agreed?","En líneas generales, coincidimos en el objetivo." to "Broadly speaking, we agree on the objective.","La discrepancia está en el plazo." to "The disagreement is about the timeline.","La conclusión provisional es revisar los costes." to "The provisional conclusion is to review the costs."),"Summarise agreement, disagreement and next steps."),
        UnitSeed("Handle a difficult phone call","High-stakes service conversation", listOf("Quisiera dejar constancia" to "I would like to put on record","La gestión" to "The handling","La incidencia sigue abierta" to "The issue remains open","Escalar el caso" to "Escalate the case","Confirmación por escrito" to "Written confirmation"),"Use precise references and request written confirmation.", listOf("La incidencia sigue abierta desde el lunes." to "The issue has remained open since Monday.","Quisiera dejar constancia de las llamadas anteriores." to "I would like to put the previous calls on record.","Voy a escalar el caso." to "I will escalate the case.","Agradecería una confirmación por escrito." to "I would appreciate written confirmation."),"Manage a difficult call and request a clear next action."),
        UnitSeed("Debate ethics and technology","Abstract argument", listOf("La privacidad" to "Privacy","La responsabilidad" to "Responsibility","El consentimiento" to "Consent","La transparencia" to "Transparency","Plantear un dilema" to "Raise a dilemma"),"Use concession, contrast and conditional structures to develop a nuanced argument.", listOf("¿Debería regularse esta tecnología?" to "Should this technology be regulated?","Sí, siempre que se protejan los derechos individuales." to "Yes, provided individual rights are protected.","¿Limitaría la innovación?" to "Would it limit innovation?","Podría hacerlo, aunque también aumentaría la transparencia." to "It could, although it would also increase transparency."),"Develop a nuanced argument with a counterargument."),
        UnitSeed("Final B2 simulation","Independent real-world interaction", listOf("Plantear una cuestión" to "Raise an issue","Argumentar" to "To argue","Negociar" to "To negotiate","Aclarar" to "To clarify","Cerrar un acuerdo" to "Close an agreement"),"Combine fluent interaction, register control and precise linking.", listOf("Necesitamos revisar la propuesta antes de aprobarla." to "We need to review the proposal before approving it.","¿Qué aspecto le preocupa?" to "Which aspect concerns you?","El plazo y los recursos disponibles." to "The timeline and available resources.","Podemos ajustar ambos y cerrar un acuerdo." to "We can adjust both and reach an agreement."),"Complete a multi-step conversation: explain, negotiate, clarify and agree.")
    )
)

private val course: List<Lesson> = levelNames.flatMapIndexed { levelIndex, level ->
    unitSeeds[levelIndex].map { seed ->
        Lesson(level, seed.title, seed.topic, seed.words, seed.grammar, seed.dialogue, seed.task)
    }
}

private val vocab = listOf(
    Vocab("Hola","Hello","OH-lah"), Vocab("Gracias","Thank you","GRAH-see-ahs"),
    Vocab("Por favor","Please","por fah-VOR"), Vocab("Agua","Water","AH-gwah"),
    Vocab("Amigo / amiga","Friend","ah-MEE-goh / ah-MEE-gah"),
    Vocab("Casa","House","KAH-sah"), Vocab("Trabajo","Work / job","trah-BAH-hoh"),
    Vocab("Hoy","Today","oy"), Vocab("Mañana","Tomorrow / morning","mah-NYAH-nah"),
    Vocab("Sí / No","Yes / No","see / noh"), Vocab("Perdón","Sorry / excuse me","pehr-DON"),
    Vocab("Necesito ayuda","I need help","neh-seh-SEE-toh ah-YOO-dah")
)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status -> if (status == TextToSpeech.SUCCESS) tts?.language = Locale("es", "ES"); tts?.setSpeechRate(0.92f); tts?.setPitch(1.0f) }
        val prefs = getSharedPreferences("holabyaj", MODE_PRIVATE)
        setContent { HolaByAJApp(
            initialDone = prefs.getInt("done", 0),
            onProgress = { prefs.edit().putInt("done", it).apply() },
            speak = { phrase -> tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "holabyaj") }
        ) }
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolaByAJApp(initialDone: Int, onProgress: (Int)->Unit, speak: (String)->Unit) {
    var page by remember { mutableStateOf("Home") }
    var done by remember { mutableIntStateOf(initialDone.coerceIn(0, course.size)) }
    var selectedLesson by remember { mutableIntStateOf(0) }
    var vocabIndex by remember { mutableIntStateOf(0) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var quizAnswer by remember { mutableStateOf("") }
    var quizFeedback by remember { mutableStateOf("") }
    var quizScore by remember { mutableIntStateOf(0) }
    var spokenText by remember { mutableStateOf("Tap the microphone and say: Hola") }
    val context = LocalContext.current
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && SpeechRecognizer.isRecognitionAvailable(context)) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-ES")
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            try {
                val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
                recognizer.setRecognitionListener(object : android.speech.RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        spokenText = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: "No speech detected. Try again."
                        recognizer.destroy()
                    }
                    override fun onError(error: Int) { spokenText = "Could not recognise that. Try again."; recognizer.destroy() }
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                recognizer.startListening(intent)
                spokenText = "Listening…"
            } catch (_: Exception) { spokenText = "Speech recognition is unavailable on this device." }
        } else spokenText = "Speech recognition is unavailable or permission was denied."
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Forest, secondary = Green, background = Cream)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("HolaByAJ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp); Text("SPANISH IMMERSION • A1–B2", color = Color(0xFFBDE7D8), fontSize = 10.sp, letterSpacing = 1.5.sp) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Forest)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    listOf("Home","Course","Listen","Speak","Practice","Progress").forEach { item ->
                        val icon = when(item) { "Home"->Icons.Default.Home; "Course"->Icons.Default.MenuBook; "Listen"->Icons.Default.Headphones; "Speak"->Icons.Default.Mic; "Practice"->Icons.Default.Mic; else->Icons.Default.Insights }
                        NavigationBarItem(selected = page == item, onClick = { page = item }, icon = { Icon(icon, null) }, label = { Text(item, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Green, selectedTextColor = Forest, indicatorColor = Mint))
                    }
                }
            },
            containerColor = Cream
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when(page) {
                    "Home" -> HomeScreen(done, { page = "Course"; selectedLesson = done.coerceAtMost(course.lastIndex) })
                    "Course" -> CourseScreen(selectedLesson, { selectedLesson = it }, done, { idx ->
                        if (idx >= done && done < course.size) { done = idx + 1; onProgress(done) }
                        page = "Home"
                    }, speak)
                    "Listen" -> ListenHubScreen(vocabIndex, { vocabIndex = it }, speak)
                    "Speak" -> SpeakStudioScreen(spokenText, { micPermission.launch(Manifest.permission.RECORD_AUDIO) }, speak)
                    "Practice" -> PracticeScreen(quizIndex, quizAnswer, quizFeedback, quizScore,
                        { quizAnswer = it; quizFeedback = "" },
                        { 
                            val correct = listOf("Hello","Thank you","Please","Water","Friend")[quizIndex % 5]
                            if (quizAnswer == correct) { quizFeedback = "Correct! ¡Muy bien!"; quizScore++ }
                            else quizFeedback = "Not quite. The answer is $correct."
                        },
                        { quizIndex = (quizIndex + 1) % 5; quizAnswer = ""; quizFeedback = "" },
                        spokenText, { micPermission.launch(Manifest.permission.RECORD_AUDIO) }, speak
                    )
                    else -> ProgressScreen(done, quizScore)
                }
            }
        }
    }
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Column(Modifier.padding(bottom = 14.dp)) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Forest)
        Text(subtitle, color = Color.DarkGray, fontSize = 14.sp)
    }
}
@Composable
fun HomeScreen(done: Int, start: ()->Unit) {
    val percent = (done.toFloat() / course.size).coerceIn(0f, 1f)
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("YOUR SPANISH JOURNEY", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("¡Hola!", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Ready for a little Spanish today?", color = Color(0xFF65736F), fontSize = 14.sp)
                }
                Surface(shape = RoundedCornerShape(18.dp), color = Mint, modifier = Modifier.size(54.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("🇪🇸", fontSize = 27.sp) }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(26.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("YOUR SPANISH LEARNING PATH", color = Color(0xFFBDE7D8), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text("Build your Spanish
one step at a time.", color = Color.White, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("✦", color = Color(0xFF8DE0BD), fontSize = 42.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$done of ${course.size} lessons", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("${(percent * 100).toInt()}%", color = Color(0xFFBDE7D8), fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { percent }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(0xFF8DE0BD), trackColor = Color(0xFF42665E))
                    Button(onClick = start, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest), shape = RoundedCornerShape(14.dp)) {
                        Text(if (done < course.size) "Continue learning" else "Review lessons", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp)); Icon(Icons.Default.ArrowForward, null)
                    }
                }
            }
        }
        item {
            Text("Explore your tools", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("📚", "Lessons", "Learn step by step", Modifier.weight(1f))
                QuickTile("🗂️", "Vocabulary", "Useful daily words", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("🎧", "Listening", "Hear Spanish aloud", Modifier.weight(1f))
                QuickTile("🎙️", "Speaking", "Practise out loud", Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Mint, shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Lightbulb, null, tint = Green) } }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Daily tip", fontWeight = FontWeight.Bold, color = Ink)
                        Text("Say one Spanish phrase out loud today. Small, regular practice helps build confidence.", color = Color(0xFF65736F), fontSize = 13.sp)
                    }
                }
            }
        }
        item { Text("Courses: A1 • A2 • B1 • B2", color = Color(0xFF71807B), fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)) }
    }
}

@Composable
fun QuickTile(emoji: String, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(19.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(emoji, fontSize = 24.sp)
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Color(0xFF71807B), fontSize = 11.sp)
        }
    }
}
@Composable
fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.padding(16.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(body, color = Color.DarkGray, fontSize = 14.sp) }
    }
}

@Composable
fun CourseScreen(selected: Int, select: (Int)->Unit, done: Int, complete: (Int)->Unit, speak: (String)->Unit) {
    var showDetail by remember(selected) { mutableStateOf(false) }
    var selectedLevel by remember { mutableStateOf("A1 Beginner") }
    val lessons = course.filter { it.level == selectedLevel }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PageTitle("Structured Spanish courses", "80 lessons from beginner to upper-intermediate.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                levelNames.forEach { level ->
                    FilterChip(selected = selectedLevel == level, onClick = { selectedLevel = level; showDetail = false },
                        label = { Text(level.substringBefore(" "), fontWeight = FontWeight.Bold) })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(selectedLevel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("${lessons.size} practical lessons • vocabulary • grammar • dialogues • speaking tasks",
                        color = Color(0xFFD8EEE6), fontSize = 12.sp)
                }
            }
        }
        itemsIndexed(lessons) { i, lesson ->
            Card(onClick = { select(course.indexOf(lesson)); showDetail = true },
                colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Mint, shape = RoundedCornerShape(12.dp)) {
                        Text("${i+1}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = Forest, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(lesson.title, fontWeight = FontWeight.Bold, color = Ink)
                        Text(lesson.topic, fontSize = 12.sp, color = Color.Gray)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Green)
                }
            }
        }
        if (showDetail) {
            val lesson = course[selected]
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text(lesson.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Forest)
                        Text("Useful vocabulary", fontWeight = FontWeight.Bold)
                        lesson.words.forEach { (es,en) ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text(es, fontWeight = FontWeight.SemiBold); Text(en, color = Color.Gray, fontSize = 13.sp) }
                                IconButton(onClick = { speak(es) }) { Icon(Icons.Default.VolumeUp, "Listen", tint = Green) }
                            }
                        }
                        HorizontalDivider()
                        Text("Grammar focus", fontWeight = FontWeight.Bold)
                        Text(lesson.tip, color = Color.DarkGray)
                        HorizontalDivider()
                        Text("Real-life conversation", fontWeight = FontWeight.Bold)
                        lesson.dialogue.forEach { (es,en) ->
                            Surface(color = Cream, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(11.dp)) {
                                    Text(es, fontWeight = FontWeight.SemiBold, color = Forest)
                                    Text(en, fontSize = 12.sp, color = Color.Gray)
                                    TextButton(onClick = { speak(es) }) { Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(5.dp)); Text("Listen") }
                                }
                            }
                        }
                        Text("Speaking task", fontWeight = FontWeight.Bold)
                        Text(lesson.task)
                        Button(onClick = { complete(selected) }, modifier = Modifier.fillMaxWidth()) { Text("Mark lesson complete") }
                    }
                }
            }
        }
    }
}



private data class MiniStory(val title: String, val spanish: String, val english: String, val focus: String)

@Composable
fun ListenHubScreen(index: Int, change: (Int)->Unit, speak: (String)->Unit) {
    var mode by remember { mutableStateOf("Stories") }
    var reveal by remember { mutableStateOf(false) }
    val stories = listOf(
        MiniStory("En la cafetería",
            "Hola, buenos días. Quiero un café con leche y una tostada, por favor. ¿Cuánto es? Son cuatro euros. Muchas gracias.",
            "Hello, good morning. I want a coffee with milk and toast, please. How much is it? It is four euros. Thank you very much.",
            "quiero • por favor • cuánto • muchas gracias"),
        MiniStory("En el supermercado",
            "Perdona, ¿dónde está el arroz? Está en el pasillo tres, al lado de la pasta. Perfecto, gracias por tu ayuda.",
            "Excuse me, where is the rice? It is in aisle three, next to the pasta. Perfect, thanks for your help.",
            "¿dónde está? • al lado de • gracias por"),
        MiniStory("En el trabajo",
            "Buenos días. Soy nuevo y hoy es mi primer día. ¿A qué hora empezamos? Empezamos a las ocho. Si necesitas ayuda, pregunta.",
            "Good morning. I am new and today is my first day. What time do we start? We start at eight. If you need help, ask.",
            "soy nuevo • primer día • empezamos • necesitas"),
        MiniStory("En el autobús",
            "Disculpe, ¿este autobús va al centro? Sí, pero tienes que bajar en la próxima parada. Muchas gracias. De nada.",
            "Excuse me, does this bus go to the centre? Yes, but you have to get off at the next stop. Thank you very much. You're welcome.",
            "¿va a...? • bajar • próxima parada • de nada")
    )
    val story = stories[index % stories.size]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageTitle("Spanish immersion room", "Understand useful Spanish in context, then repeat it aloud.")
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Stories", "Vocabulary", "Sounds").forEach { tab ->
                FilterChip(selected = mode == tab, onClick = { mode = tab; reveal = false }, label = { Text(tab) })
            }
        }
        when (mode) {
            "Stories" -> {
                Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("COMPREHENSIBLE INPUT • ${index % stories.size + 1}/${stories.size}",
                            color = Color(0xFFBDE7D8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(story.title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text(story.spanish, color = Color.White, fontSize = 19.sp, lineHeight = 28.sp)
                        Button(onClick = { speak(story.spanish) }, modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest)) {
                            Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(8.dp)); Text("Listen in Spanish")
                        }
                    }
                }
                OutlinedButton(onClick = { reveal = !reveal }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (reveal) "Hide English meaning" else "Reveal English meaning")
                }
                if (reveal) InfoCard("Meaning", story.english)
                InfoCard("Words to notice", story.focus)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { change((index - 1).coerceAtLeast(0)) }, modifier = Modifier.weight(1f)) { Text("Previous") }
                    Button(onClick = { change((index + 1) % stories.size) }, modifier = Modifier.weight(1f)) { Text("Next story") }
                }
                Text("Learning loop: listen once without translating, listen again, reveal the meaning, then repeat the Spanish aloud.",
                    color = Color.Gray, fontSize = 12.sp)
            }
            "Vocabulary" -> {
                val word = vocab[index % vocab.size]
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("USEFUL WORD ${index % vocab.size + 1}/${vocab.size}", color = Green, fontWeight = FontWeight.Bold)
                        Text(word.es, fontSize = 34.sp, color = Forest, fontWeight = FontWeight.Bold)
                        Text(word.en, fontSize = 21.sp)
                        Text("Pronunciation: ${word.say}", color = Color.Gray)
                        FilledTonalButton(onClick = { speak(word.es) }) {
                            Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(8.dp)); Text("Hear the word")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { change((index - 1).coerceAtLeast(0)) }, modifier = Modifier.weight(1f)) { Text("Previous") }
                    Button(onClick = { change((index + 1) % vocab.size) }, modifier = Modifier.weight(1f)) { Text("Next word") }
                }
                InfoCard("Remember it in context", "Listen to the word, say it aloud, and try to use it in a sentence of your own.")
            }
            else -> {
                val pairs = listOf(
                    Triple("pero", "perro", "pero = but • perro = dog"),
                    Triple("casa", "caza", "casa = house • caza = hunting"),
                    Triple("pala", "pala", "Listen for clear Spanish vowels: a, e, i, o, u"),
                    Triple("caro", "carro", "caro = expensive • carro = car in some regions")
                )
                var soundIndex by remember { mutableIntStateOf(0) }
                val pair = pairs[soundIndex % pairs.size]
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("TRAIN YOUR EAR", color = Green, fontWeight = FontWeight.Bold)
                        Text("Listen carefully to the difference", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text(pair.first, fontSize = 30.sp, color = Forest, fontWeight = FontWeight.Bold)
                        FilledTonalButton(onClick = { speak(pair.first) }, modifier = Modifier.fillMaxWidth()) { Text("Listen to A") }
                        Text(pair.second, fontSize = 30.sp, color = Forest, fontWeight = FontWeight.Bold)
                        FilledTonalButton(onClick = { speak(pair.second) }, modifier = Modifier.fillMaxWidth()) { Text("Listen to B") }
                        Text(pair.third, color = Color.Gray)
                        Button(onClick = { soundIndex = (soundIndex + 1) % pairs.size }, modifier = Modifier.fillMaxWidth()) { Text("Next sound pair") }
                    }
                }
                Text("Audio is spoken by your phone's Spanish text-to-speech voice. For real native-speaker video/audio libraries, add licensed recordings in a later content release.",
                    color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun WordsScreen(index: Int, change: (Int)->Unit, speak: (String)->Unit) {
    val word = vocab[index]
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageTitle("Vocabulary deck", "Everyday Spanish with English meanings.")
        LinearProgressIndicator(progress = { (index+1).toFloat()/vocab.size }, modifier = Modifier.fillMaxWidth())
        Card(Modifier.fillMaxWidth().weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("WORD ${index+1} OF ${vocab.size}", color = Green, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(24.dp))
                Text(word.es, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Forest)
                Text(word.en, fontSize = 22.sp)
                Spacer(Modifier.height(10.dp))
                Text("Pronunciation: ${word.say}", color = Color.Gray)
                Spacer(Modifier.height(20.dp))
                FilledTonalButton(onClick = { speak(word.es) }) { Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(8.dp)); Text("Listen") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { change((index-1).coerceAtLeast(0)) }, modifier = Modifier.weight(1f)) { Text("Previous") }
            Button(onClick = { change((index+1)%vocab.size) }, modifier = Modifier.weight(1f)) { Text("Next word") }
        }
    }
}


private data class PronunciationPrompt(val level: String, val spanish: String, val meaning: String, val tip: String)

private val pronunciationPrompts = listOf(
    PronunciationPrompt("A1", "Hola, ¿cómo estás?", "Hello, how are you?", "Keep the vowels clear: o-la, co-mo, es-tas."),
    PronunciationPrompt("A1", "Quisiera un café con leche, por favor.", "I would like a coffee with milk, please.", "Quisiera has four clear syllables: quie-sie-ra."),
    PronunciationPrompt("A1", "¿Dónde está la parada de autobús?", "Where is the bus stop?", "In Spanish, d is softer between vowel sounds."),
    PronunciationPrompt("A2", "Ayer fui al supermercado y compré fruta.", "Yesterday I went to the supermarket and bought fruit.", "Notice the stress: a-YER, com-PRÉ."),
    PronunciationPrompt("A2", "¿Podría repetirlo un poco más despacio?", "Could you repeat it a little more slowly?", "Link podría repetirlo smoothly, without rushing."),
    PronunciationPrompt("B1", "Aunque estaba cansado, terminé todo el trabajo.", "Although I was tired, I finished all the work.", "Keep the rhythm steady and make the final -é in terminé clear."),
    PronunciationPrompt("B1", "Me gustaría saber si hay alguna habitación disponible.", "I would like to know whether a room is available.", "Keep the syllables in gustaría distinct: gus-ta-rí-a."),
    PronunciationPrompt("B2", "Desde mi punto de vista, convendría analizar las alternativas.", "From my point of view, it would be advisable to analyse the alternatives.", "Give the sentence a natural rhythm; stress vista, vendría/con-vendría, and alternativas.")
)

private fun cleanSpanish(text: String): List<String> {
    val normalized = java.text.Normalizer.normalize(text.lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
    return Regex("[a-zñü]+").findAll(normalized).map { it.value }.toList()
}

private fun wordEditDistance(a: List<String>, b: List<String>): Int {
    val dp = Array(a.size + 1) { IntArray(b.size + 1) }
    for (i in 0..a.size) dp[i][0] = i
    for (j in 0..b.size) dp[0][j] = j
    for (i in 1..a.size) for (j in 1..b.size) {
        val cost = if (a[i - 1] == b[j - 1]) 0 else 1
        dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
    }
    return dp[a.size][b.size]
}

private fun transcriptMatchScore(target: String, heard: String): Int {
    val expected = cleanSpanish(target)
    val actual = cleanSpanish(heard)
    if (expected.isEmpty() || actual.isEmpty()) return 0
    val distance = wordEditDistance(expected, actual)
    return ((1.0 - distance.toDouble() / maxOf(expected.size, actual.size)) * 100).toInt().coerceIn(0, 100)
}

@Composable
fun SpeakStudioScreen(spoken: String, record: () -> Unit, speak: (String) -> Unit) {
    var mode by remember { mutableStateOf("Pronunciation") }
    var promptIndex by remember { mutableIntStateOf(0) }
    var showMeaning by remember { mutableStateOf(false) }
    val prompt = pronunciationPrompts[promptIndex]
    val score = transcriptMatchScore(prompt.spanish, spoken)
    val expected = cleanSpanish(prompt.spanish)
    val actual = cleanSpanish(spoken)
    val missing = expected.filterIndexed { i, word -> actual.getOrNull(i) != word }.distinct().take(6)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageTitle("Speak & pronunciation studio", "Listen to Spanish, repeat it, and compare the speech transcript.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == "Pronunciation", onClick = { mode = "Pronunciation" }, label = { Text("Pronunciation") })
            FilterChip(selected = mode == "Conversation", onClick = { mode = "Conversation" }, label = { Text("Role-play") })
        }
        if (mode == "Conversation") {
            TalkScreen(spoken, record, speak)
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${prompt.level} • PRONUNCIATION PRACTICE", color = Color(0xFFBDE7D8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(prompt.spanish, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                    Button(onClick = { speak(prompt.spanish) }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest)) {
                        Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(8.dp)); Text("Listen to Spain Spanish (es-ES)")
                    }
                }
            }
            OutlinedButton(onClick = { showMeaning = !showMeaning }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showMeaning) "Hide translation" else "Show English translation")
            }
            if (showMeaning) InfoCard("English meaning", prompt.meaning)
            InfoCard("Pronunciation tip", prompt.tip)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your turn", fontWeight = FontWeight.Bold, color = Forest, fontSize = 18.sp)
                    Text("Tap record and say the Spanish sentence. Allow microphone access when Android asks.", color = Color.Gray, fontSize = 13.sp)
                    Text(spoken, color = Ink, fontWeight = FontWeight.Medium)
                    Button(onClick = record, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Mic, null); Spacer(Modifier.width(8.dp)); Text("Record my Spanish")
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Transcript match", color = Forest, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$score%", color = if (score >= 80) Green else Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Text("text match estimate", color = Color.Gray, fontSize = 12.sp)
                    }
                    LinearProgressIndicator(progress = { score / 100f }, modifier = Modifier.fillMaxWidth(), color = Green)
                    Text(when {
                        spoken.startsWith("Tap the microphone") || spoken == "Listening…" -> "Record your voice to receive a transcript comparison."
                        score >= 90 -> "Excellent transcript match. Now focus on natural rhythm and clarity."
                        score >= 70 -> "Good attempt. Listen again and practise the words that were missed."
                        else -> "Keep practising. Speak at a comfortable pace and check that Spanish recognition is enabled."
                    }, color = Color.Gray, fontSize = 13.sp)
                    Text("Speech recognised by your phone:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(spoken, color = Ink)
                    if (missing.isNotEmpty() && actual.isNotEmpty()) {
                        Text("Words to practise: ${missing.joinToString(", ")}", color = Color(0xFF9A5B16), fontSize = 13.sp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { promptIndex = (promptIndex - 1).coerceAtLeast(0); showMeaning = false },
                    modifier = Modifier.weight(1f)) { Text("Previous") }
                Button(onClick = { promptIndex = (promptIndex + 1) % pronunciationPrompts.size; showMeaning = false },
                    modifier = Modifier.weight(1f)) { Text("Next phrase") }
            }
            Text("Important: this percentage compares the words recognised by Android with the target sentence. It is not a true acoustic pronunciation grade and cannot reliably judge accent, intonation or individual sounds. For phoneme-level scoring, HolaByAJ needs a dedicated speech-assessment service.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
fun TalkScreen(spoken: String, record: ()->Unit, speak: (String)->Unit) {
    val scenarios = listOf(
        Triple("At a café", listOf("Buenos días. ¿Qué desea?" to "Good morning. What would you like?", "¿Algo más?" to "Anything else?", "¿Va a tomar aquí o para llevar?" to "For here or takeaway?"),
            listOf(listOf("quisiera","quiero"), listOf("no","sí","gracias"), listOf("aquí","llevar"))),
        Triple("At a supermarket", listOf("Hola, ¿puedo ayudarle?" to "Hello, can I help you?", "¿Busca algo en concreto?" to "Are you looking for something specific?", "La caja está al fondo." to "The checkout is at the back."),
            listOf(listOf("busco","dónde","leche","pan"), listOf("sí","gracias"), listOf("vale","gracias"))),
        Triple("At a hostel", listOf("Buenas tardes. ¿Tiene una reserva?" to "Good afternoon. Do you have a reservation?", "¿Necesita saber dónde está la cocina?" to "Do you need to know where the kitchen is?", "El desayuno se sirve de ocho a diez." to "Breakfast is served from eight to ten."),
            listOf(listOf("reserva","sí","tengo"), listOf("cocina","dónde","sí"), listOf("gracias","perfecto"))),
        Triple("At work", listOf("Hola, ¿es tu primer día?" to "Hi, is it your first day?", "¿Has entendido la tarea?" to "Did you understand the task?", "Si necesitas ayuda, avísame." to "If you need help, let me know."),
            listOf(listOf("sí","primer","día"), listOf("sí","no","entendido","repite"), listOf("gracias","vale"))),
        Triple("Asking for directions", listOf("Hola, ¿qué estás buscando?" to "Hello, what are you looking for?", "La estación está cerca." to "The station is nearby.", "Sigue recto y gira a la derecha." to "Go straight and turn right."),
            listOf(listOf("busco","estación","centro"), listOf("gracias","cómo"), listOf("vale","muchas gracias")))
    )
    var scenarioIndex by remember { mutableIntStateOf(0) }
    var turn by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf("") }
    val scenario = scenarios[scenarioIndex]
    val current = scenario.second[turn]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageTitle("Live speaking room", "Speak one turn at a time. Spanish speech recognition + spoken replies.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            scenarios.forEachIndexed { i, item ->
                FilterChip(selected = scenarioIndex == i, onClick = { scenarioIndex = i; turn = 0; history = "" }, label = { Text(item.first) })
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SCENARIO ${scenarioIndex+1} • TURN ${turn+1}/${scenario.second.size}", color = Color(0xFFBDE7D8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(scenario.first, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("AI partner says:", color = Color(0xFFBDE7D8), fontSize = 12.sp)
                Text(current.first, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(current.second, color = Color(0xFFD8EEE6), fontSize = 13.sp)
                Button(onClick = { speak(current.first) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(8.dp)); Text("Listen to the Spanish line")
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your turn", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Forest)
                Text("Answer naturally in Spanish. The phone will convert your speech into text.", color = Color.Gray, fontSize = 13.sp)
                Text(spoken, color = Ink, fontWeight = FontWeight.Medium)
                Button(onClick = record, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Mic, null); Spacer(Modifier.width(8.dp)); Text("Tap and speak Spanish")
                }
                Text("Tip: say a complete sentence. If recognition is inaccurate, try speaking slowly and clearly.", color = Color.Gray, fontSize = 12.sp)
                OutlinedButton(onClick = {
                    history += "• ${current.first}\n• $spoken\n"
                    if (turn < scenario.second.lastIndex) turn++ else { turn = 0; history += "Scenario completed. ¡Muy bien!\n" }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (turn < scenario.second.lastIndex) "Next conversation turn" else "Finish scenario") }
            }
        }
        if (history.isNotBlank()) InfoCard("Conversation history", history)
        Text("This is live, turn-by-turn voice practice using Android speech recognition and Spanish text-to-speech. It is not an open-ended AI voice agent yet.", fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun PracticeScreen(index: Int, answer: String, feedback: String, score: Int, setAnswer: (String)->Unit, check: ()->Unit, next: ()->Unit, spoken: String, record: ()->Unit, speak: (String)->Unit) {
    val prompts = listOf(
        Triple("What does “Hola” mean?","Hello", listOf("Hello","Goodbye","Please")),
        Triple("What does “Gracias” mean?","Thank you", listOf("Sorry","Thank you","Good morning")),
        Triple("How do you say “Please”?","Por favor", listOf("Adiós","Por favor","Agua")),
        Triple("What does “Agua” mean?","Water", listOf("Food","Water","House")),
        Triple("What does “Amigo” mean?","Friend", listOf("Friend","Work","Today"))
    )
    val q = prompts[index]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PageTitle("Quick review quiz", "Short checks to reinforce vocabulary. Session score: $score")
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("QUESTION ${index+1} / 5", color = Green, fontWeight = FontWeight.Bold)
                Text(q.first, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                q.third.forEach { option ->
                    Row(Modifier.fillMaxWidth().clickable { setAnswer(option) }.background(if(answer==option) Color(0xFFE0F2E8) else Cream, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = answer==option, onClick = { setAnswer(option) }); Text(option)
                    }
                }
                Button(onClick = check, enabled = answer.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Check answer") }
                if(feedback.isNotBlank()) Text(feedback, color = if(feedback.startsWith("Correct")) Green else Color(0xFFB05B24), fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = next, modifier = Modifier.fillMaxWidth()) { Text("Next question") }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pronunciation warm-up", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Say: Hola, me llamo… Mucho gusto.")
                Text("Recognition: $spoken", color = Color.Gray)
                Button(onClick = record, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Mic, null); Spacer(Modifier.width(8.dp)); Text("Record a phrase") }
                OutlinedButton(onClick = { speak("Hola, me llamo. Mucho gusto.") }, modifier = Modifier.fillMaxWidth()) { Text("Listen to example") }
            }
        }
    }
}

@Composable
fun ProgressScreen(done: Int, score: Int) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageTitle("Your progress", "Track your Spanish learning journey.")
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Course completion", fontWeight = FontWeight.Bold)
                Text("$done of ${course.size} units", fontSize = 26.sp, color = Forest, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { done.toFloat()/course.size }, modifier = Modifier.fillMaxWidth())
                HorizontalDivider()
                Text("Quiz correct answers recorded this session", fontWeight = FontWeight.Bold)
                Text("$score", fontSize = 26.sp, color = Green, fontWeight = FontWeight.Bold)
            }
        }
        InfoCard("Keep going", "Try one short lesson each day. Revisit vocabulary and listen to each phrase out loud.")
        Text("Completed lessons are saved on this device. Speaking uses your Android speech service and Spanish text-to-speech.", fontSize = 13.sp, color = Color.Gray)
    }
}
