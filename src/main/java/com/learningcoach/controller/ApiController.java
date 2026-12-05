package com.learningcoach.controller;
import com.learningcoach.dto.*;
import com.learningcoach.model.*;
import com.learningcoach.repository.SubjectRepository;
import com.learningcoach.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {
 private final SubjectService subjects; private final StudySessionService sessions; private final CoachService coach;
 private final SubjectRepository subjectRepo;
 public ApiController(SubjectService s,StudySessionService ss,CoachService c,SubjectRepository sr){subjects=s;sessions=ss;coach=c;subjectRepo=sr;}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){
  return Map.of("subjects",subjectRepo.count(),"sessions",sessions.totalSessions(),
   "minutes",sessions.totalMinutes(),"subjectList",subjects.all(),"recentSessions",sessions.recent());
 }
 @GetMapping("/subjects") public List<Subject> allSubjects(){return subjects.all();}
 @PostMapping("/subjects") @ResponseStatus(HttpStatus.CREATED) public Subject addSubject(@Valid @RequestBody SubjectRequest r){return subjects.add(r);}
 @DeleteMapping("/subjects/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteSubject(@PathVariable Long id){subjects.delete(id);}
 @GetMapping("/sessions") public List<StudySession> recentSessions(){return sessions.recent();}
 @PostMapping("/sessions") @ResponseStatus(HttpStatus.CREATED) public StudySession addSession(@Valid @RequestBody SessionRequest r){return sessions.add(r);}
 @PostMapping("/coach/ask") public Map<String,String> ask(@Valid @RequestBody CoachRequest r){CoachService.Reply rep=coach.answer(r.question(),r.history());return Map.of("answer",rep.answer(),"source",rep.source());}
 @GetMapping("/coach/status") public Map<String,Object> coachStatus(){return Map.of("aiEnabled",coach.aiEnabled(),"model",coach.model());}
 @GetMapping("/analytics") public Map<String,Object> analytics(){return sessions.analytics();}


 private static final Map<String,Map<String,List<QuizQuestion>>> QUIZZES = createQuizzes();
 private static Map<String,Map<String,List<QuizQuestion>>> createQuizzes(){
  Map<String,Map<String,List<QuizQuestion>>> bank=new LinkedHashMap<>();
  addTopic(bank,"Mathematics","Algebra",
   q("If 3x - 7 = 2x + 9, what is x?", "14","16","2","-16",1,"Move the x terms to one side and constants to the other."),
   q("The roots of x² - 5x + 6 = 0 are:", "(2, 3)","(-2, -3)","(1, 6)","(−1, −6)",0,"Factor the quadratic into two linear factors."),
   q("If f(x)=2x²-3x, then f'(x) is:", "4x - 3","2x - 3","4x² - 3","2x²",0,"Apply the power rule term by term."));
  addTopic(bank,"Mathematics","Calculus",
   q("Evaluate ∫(6x² - 4x + 3) dx.", "2x³ - 2x² + 3x + C","6x³ - 4x² + 3x + C","2x³ - 4x + C","3x² - 2x + 3 + C",0,"Integrate each power by increasing its exponent by one."),
   q("The derivative of sin(x)·x is:", "sin(x)+x cos(x)","cos(x)","x sin(x)","sin(x)-x cos(x)",0,"Use the product rule."),
   q(" lim (x²-9)/(x-3), as x approaches 3, equals:", "3","6","9","Does not exist",1,"Factor the numerator before substituting."));
  addTopic(bank,"Mathematics","Probability",
   q("A fair die is rolled twice. What is the probability of getting two sixes?", "1/6","1/12","1/36","1/18",2,"The two independent outcomes' probabilities are multiplied."),
   q("How many distinct arrangements can be made from the letters A, B, C?", "3","6","9","12",1,"Use the factorial of the number of distinct letters."),
   q("If P(A)=0.4 and P(B)=0.5 and A, B are independent, P(A∩B) is:", "0.9","0.2","0.1","0.45",1,"For independent events, multiply their probabilities."));
  addTopic(bank,"Science","Physics",
   q("A 2 kg object accelerates at 3 m/s². What net force acts on it?", "1.5 N","5 N","6 N","9 N",2,"Apply Newton's second law."),
   q("A 12 V source is connected across a 4 Ω resistor. Current is:", "0.33 A","3 A","8 A","48 A",1,"Use Ohm's law relating voltage, current and resistance."),
   q("Which quantity remains constant in uniform circular motion?", "Velocity","Acceleration vector","Speed","Momentum vector",2,"Direction changes continuously, but consider the magnitude."));
  addTopic(bank,"Science","Chemistry",
   q("How many moles are present in 18 g of water (molar mass 18 g/mol)?", "0.5 mol","1 mol","2 mol","18 mol",1,"Divide mass by molar mass."),
   q("Which type of bond forms by sharing electron pairs?", "Ionic","Metallic","Covalent","Hydrogen",2,"Think of non-metal atoms sharing valence electrons."),
   q("A solution with pH 3 is how many times more acidic than pH 5?", "2 times","10 times","100 times","1000 times",2,"Each pH unit represents a tenfold change in hydrogen-ion concentration."));
  addTopic(bank,"Science","Biology",
   q("Which organelle is the primary site of aerobic respiration?", "Ribosome","Mitochondrion","Golgi apparatus","Lysosome",1,"It is often called the cell's energy-producing organelle."),
   q("During DNA replication, which enzyme joins Okazaki fragments?", "Helicase","DNA ligase","Primase","RNA polymerase",1,"It seals breaks in the sugar-phosphate backbone."),
   q("Which blood component is mainly responsible for clotting?", "Erythrocytes","Leukocytes","Platelets","Plasma",2,"These cell fragments gather at an injury site."));
  addTopic(bank,"Java","Core Java",
   q("Which statement about Java's HashMap is correct?", "It preserves insertion order","It permits one null key","It sorts keys automatically","It is synchronized by default",1,"Consider its key uniqueness and ordering guarantees."),
   q("What does method overloading require?", "Same name with different parameter lists","Same signature in a subclass","Different return type only","A static method only",0,"The compiler distinguishes calls by their parameter lists."),
   q("Which is true about an interface default method?", "It cannot have a body","It is declared with the default keyword","It must be private","It cannot be overridden",1,"Default methods provide inherited behavior in interfaces."));
  addTopic(bank,"Java","OOP & Collections",
   q("Which principle allows one interface to represent different concrete implementations?", "Encapsulation","Polymorphism","Compilation","Serialization",1,"The same operation can behave differently for different object types."),
   q("What is the average lookup time for HashMap by key under good hash distribution?", "O(1)","O(log n)","O(n)","O(n log n)",0,"Hash-based access is typically constant time on average."),
   q("Which collection rejects duplicate elements?", "ArrayList","LinkedList","HashSet","Vector",2,"Choose the Set implementation."));
  addTopic(bank,"C Programming","Pointers & Memory",
   q("What does *ptr evaluate to when ptr is a valid int pointer?", "The address stored in ptr","The integer value at the pointed location","The size of the pointer","A new pointer",1,"The unary dereference operator accesses the pointed-to object."),
   q("Which function releases memory allocated by malloc()?", "remove()","delete()","free()","clear()",2,"C provides a standard library function for deallocation."),
   q("What is the value of sizeof(char) in C?", "Always 1 byte","Always 2 bytes","Always 4 bytes","Depends on compiler",0,"The C standard defines this size in units of bytes."));
  addTopic(bank,"C Programming","Functions & Arrays",
   q("In C, array elements are indexed starting at:", "-1","0","1","Depends on array size",1,"The first element is at the base address with zero offset."),
   q("What does a function's return type void indicate?", "It returns integer zero","It returns no value","It accepts no arguments","It is recursive",1,"The return type describes the value sent back to the caller."),
   q("When an array is passed to a function in C, it is typically adjusted to:", "A copy of the whole array","A pointer to its first element","A linked list","A structure",1,"Function parameters do not receive a full array copy by default."));
  return bank;
 }
 private static QuizQuestion q(String question,String a,String b,String c,String d,int answer,String explanation){
  return new QuizQuestion(question,List.of(a,b,c,d),answer,explanation);
 }
 private static void addTopic(Map<String,Map<String,List<QuizQuestion>>> bank,String subject,String topic,QuizQuestion... questions){
  bank.computeIfAbsent(subject,k->new LinkedHashMap<>()).put(topic,List.of(questions));
 }
 private record QuizQuestion(String question,List<String> options,int answer,String explanation){}
 public record QuizSubmission(String subject,String topic,String difficulty,List<Integer> answers){}
 @GetMapping("/quiz/subjects") public List<String> quizSubjects(){return new ArrayList<>(QUIZZES.keySet());}
 @GetMapping("/quiz/topics") public List<String> quizTopics(@RequestParam String subject){
  Map<String,List<QuizQuestion>> topics=QUIZZES.get(subject); if(topics==null) throw new IllegalArgumentException("Unknown quiz subject");
  return new ArrayList<>(topics.keySet());
 }
 @GetMapping("/quiz/questions") public List<Map<String,Object>> quizQuestions(@RequestParam String subject,@RequestParam String topic,@RequestParam(defaultValue="Advanced") String difficulty){
  List<QuizQuestion> questions=topicQuestions(subject,topic);
  return questions.stream().map(q->Map.<String,Object>of("question",q.question(),"options",q.options(),"difficulty",difficulty)).toList();
 }
 private List<QuizQuestion> topicQuestions(String subject,String topic){
  Map<String,List<QuizQuestion>> topics=QUIZZES.get(subject);
  if(topics==null || !topics.containsKey(topic)) throw new IllegalArgumentException("Please choose a valid subject and topic");
  return topics.get(topic);
 }
 @PostMapping("/quiz/submit") public Map<String,Object> submitQuiz(@RequestBody QuizSubmission submission){
  List<QuizQuestion> questions=topicQuestions(submission.subject(),submission.topic());
  if(submission.answers()==null || submission.answers().size()!=questions.size()) throw new IllegalArgumentException("Please answer all questions");
  int score=0; List<Map<String,Object>> review=new ArrayList<>();
  for(int i=0;i<questions.size();i++){QuizQuestion q=questions.get(i); Integer selected=submission.answers().get(i); if(selected==null||selected<0||selected>=q.options().size()) throw new IllegalArgumentException("Invalid answer selection"); boolean correct=selected==q.answer(); if(correct)score++; review.add(Map.of("question",q.question(),"correct",correct,"correctAnswer",q.options().get(q.answer()),"explanation",q.explanation()));}
  return Map.of("subject",submission.subject(),"topic",submission.topic(),"score",score,"total",questions.size(),"percentage",score*100/questions.size(),"review",review);
 }
 @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
 public Map<String,String> badRequest(IllegalArgumentException e){return Map.of("error",e.getMessage());}
}
