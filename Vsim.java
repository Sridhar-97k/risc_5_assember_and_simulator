//On my honor, I have neither given nor received any unauthorized aid on this assignment.
/*
 * Name    : Sridhar Kumar
 * UFID    : 85431759
 * UF email: f.sridharkumar@ufl.edu
 * */
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Vsim {

	
	class Instruction {
		private String opcode;
		private Integer address;
		private int category;
		private String instruction;

		public Instruction(int current_address) {
			this.address = current_address;
		}

		public void setCategory(int cat) {
			this.category = cat;
		}

		public int getCategory() {
			return category;
		}

		public String getOpcode() {
			return opcode;
		}

		public void setOpcode(String op) {
			this.opcode = op;
		}

		public int getAddress() {
			return address;
		}

		public String getInstruction() {
			return instruction;
		}

		public void setActualInstructionString(String instruction) {
			this.instruction = instruction;

		}

	}

	class Register {
		private Integer value;
		private String id;

		Register(String id, int value) {
			this.id = id;
			this.value = value;
		}
	}

	class MemoryLocation {
		private Integer address, value;

		MemoryLocation(int address, int value) {
			this.address = address;
			this.value = value;
		}

		public int getAddress() {
			return address;
		}

		public int getValue() {
			return value;
		}

		public void setValue(Integer value2) {
			this.value = value2;

		}

	}

	private String inputFileName;
	private String output_disassembly_file = "disassembly.txt";
	String nextLine = "";
	String output_disassembly = "disassembly.txt";
	String output_simulationString = "simulation.txt";
	Integer linenumber = 0;
	Integer current_address = 256;
	private File inputfile;
	File outputFile = new File("disassembly.txt");
	File outputSimulatorFile = new File("simulation.txt");
	FileWriter fw_disassembly, fw_simulator;
	boolean masterdebug = false;
	boolean data_value_found = false;
	HashMap<String, Register> rMap = new HashMap<String, Register>();
	ArrayList<MemoryLocation> mList = new ArrayList<MemoryLocation>();
	Scanner s1;
	ArrayList<Instruction> instruction_list = new ArrayList<Instruction>();

	///////////////////////// simulator related fields
	List<Instruction> instructions = new ArrayList<Instruction>();
	Integer PC = 256;
	int result_code = 1;
	int cycle = 1;
	int current_index = 0;

	private Instruction getInstructionByAddress(int address) {
		for (Instruction trav : instruction_list) {
			if (trav.getAddress() == address)
				return trav;
		}
		return null;
	}

	public void runSimulator() {
		Register register1 = null, register2 = null, register3 = null;
		MemoryLocation m1;

		String offset;
		 while (result_code != -1) {
			Instruction inst = getInstructionByAddress(PC);
			int category = inst.getCategory();
			String op = inst.getOpcode();
			String splitStrings[] = inst.getInstruction().replace(',', ' ').split("\\s+");
			switch (category) {
			case 2:
				// register functions

				register1 = rMap.get(splitStrings[1]);
				register2 = rMap.get(splitStrings[2]);
				register3 = rMap.get(splitStrings[3]);
				switch (op) {
				case "add":
					register1.value = register2.value + register3.value;
					break;
				case "sub":
					register1.value = register2.value - register3.value;
					break;
				case "and":
					register1.value = register2.value & register3.value;
					break;
				case "or":
					register1.value = register2.value | register3.value;
					break;
				}
				PC = PC + 4;
				break;
			case 1:
				// register functions

				if (op.equals("sw")) {
					register1 = rMap.get(splitStrings[1]);
					offset = splitStrings[2].replaceFirst("#", "");
					Pattern p = Pattern.compile("(\\d+)\\((x\\d+)\\)");
					Matcher m = p.matcher(offset);
					if (m.matches()) {
						offset = m.group(1); // 324
						register2 = rMap.get(m.group(2)); // x6
					}
				} else {
					register1 = rMap.get(splitStrings[1]);
					register2 = rMap.get(splitStrings[2]);
					offset = splitStrings[3].replaceFirst("#", "");

				}

				switch (op) {
				case "beq":
					if (register1.value == register2.value)
						PC = PC + (Integer.valueOf(offset) << 1);
					else
						PC = PC + 4;
					break;
				case "bne":
					if (register1.value != register2.value)
						PC = PC + (Integer.valueOf(offset) << 1);
					else
						PC = PC + 4;
					break;
				case "blt":
					if (register1.value < register2.value)
						PC = PC + (Integer.valueOf(offset) << 1);
					else
						PC = PC + 4;
					break;
				case "sw":
					int effective_address = Integer.valueOf(offset) + register2.value;
					getMemoryLocationByAddress(effective_address).setValue(register1.value);
					PC = PC + 4;
					break;
				}

				break;
			case 3:
				// register functions

				if (op.equals("lw")) {
					register1 = rMap.get(splitStrings[1]);
					offset = splitStrings[2].replaceFirst("#", "");
					Pattern p = Pattern.compile("(\\d+)\\((x\\d+)\\)");
					Matcher m = p.matcher(offset);
					if (m.matches()) {
						offset = m.group(1); // 324
						register2 = rMap.get(m.group(2)); // x6
					}
				} else {
					register1 = rMap.get(splitStrings[1]);
					register2 = rMap.get(splitStrings[2]);
					offset = splitStrings[3].replaceFirst("#", "");
				}
				switch (op) {
				case "addi":
					register1.value = register2.value + Integer.valueOf(offset);
					break;
				case "andi":
					register1.value = register2.value & Integer.valueOf(offset);
					break;
				case "ori":
					register1.value = register2.value | Integer.valueOf(offset);
					break;
				case "sll":
				case "slli":
					register1.value = register2.value << Integer.valueOf(offset);
					break;
				case "sra":
				case "srai":
					register1.value = register2.value >> Integer.valueOf(offset);
					break;
				case "lw":
					int effective_address = Integer.valueOf(offset) + register2.value;
					m1 = getMemoryLocationByAddress(effective_address);
					register1.value = m1.getValue();
					break;
				}
				PC = PC + 4;
				break;

			case 4:
				if (op.equals("jal")) {
					register1 = rMap.get(splitStrings[1]);
					offset = splitStrings[2].replaceFirst("#", "");

					register1.value = PC + 4;
					PC = PC + (Integer.valueOf(offset) << 1);

				} else if (op.equals("break")) {
					result_code = -1;
				}
				break;
			}
			printOutSimulatorCycle(cycle, inst.getAddress(), inst.getInstruction());
			cycle++;

		}
		try {
			fw_simulator.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private MemoryLocation getMemoryLocationByAddress(int address) {
		for (MemoryLocation ml : mList) {
			if (ml.address == address)
				return ml;
		}
		return null;
	}

	private void initializeStuff() {
		try {
			fw_disassembly = new FileWriter(output_disassembly_file);
			fw_simulator = new FileWriter(outputSimulatorFile);
			initializeRegisters();

		} catch (IOException e) {

			e.printStackTrace();
		}

	}

	private void initializeRegisters() {
		for (int x = 0; x < 32; x++) {
			rMap.put("x" + x, new Register("x" + String.format("%02d", x), 0));
		}

	}

	Vsim(String inputfilename) {
		this.inputFileName = inputfilename;
		inputfile = new File(inputFileName);

	}

	private void processDataValuesForDisassembly(String bit_string, Integer current_address) {
		Integer data = getSignedValue(bit_string);
		String to_write = bit_string + "\t" + current_address + "\t" + data + "\n";
		mList.add(new MemoryLocation(current_address, data));
		try {
			fw_disassembly.write(to_write);
			if (masterdebug)
				System.out.print(to_write);
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	public static int getSignedValue(String bitString) {
		int n = bitString.length();

		if (bitString.charAt(0) == '1') {
			String twosComp = twosComplement(bitString);
			int positiveValue = Integer.parseInt(twosComp, 2);
			return -positiveValue;
		} else {
			return Integer.parseInt(bitString, 2);
		}
	}

	public static String twosComplement(String bitString) {
		StringBuilder inverted = new StringBuilder();
		for (char bit : bitString.toCharArray()) {
			inverted.append(bit == '0' ? '1' : '0');
		}

		StringBuilder result = new StringBuilder();
		int carry = 1;
		for (int i = inverted.length() - 1; i >= 0; i--) {
			int sum = (inverted.charAt(i) - '0') + carry;
			result.insert(0, sum % 2);
			carry = sum / 2;
		}

		if (result.length() > bitString.length()) {
			result = new StringBuilder(result.substring(1));
		}

		return result.toString();
	}

	private void processInstructionForDisassembly(String instruction_string, int current_address) {
		String bit_string = instruction_string;
		Instruction instruction_to_simulate = new Instruction(current_address);
		instruction_to_simulate.setCategory(getCategory(bit_string));
		instruction_to_simulate.setOpcode(getOpcode(bit_string));

		String opcode = getOpcode(bit_string);
		String instruction_to_write = bit_string + "\t" + String.valueOf(current_address), rs2, rs1, rd, rs, offset,
				offset1, offset2;
		Register register1, register2, register3;
		Integer immediate_value;
		switch (getCategory(bit_string)) {
		case 2:
			// example: add, sub, and, or
			// we get the register in the order they appear in the bit string

			rs2 = bit_string.substring(7, 12);
			rs1 = bit_string.substring(12, 17);
			rd = bit_string.substring(20, 25);

			instruction_to_write += "\t" + opcode + " " + "x".concat(String.valueOf(Integer.parseInt(rd, 2))) + ", "
					+ "x".concat(String.valueOf(Integer.parseInt(rs1, 2))) + ", "
					+ "x".concat(String.valueOf(Integer.parseInt(rs2, 2)));
			instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
					instruction_to_write.matches(".*[a-zA-Z].*")
							? instruction_to_write
									.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
							: -1));

			break;
		case 1: // example beq, bne, blt, sw
			/* This implementation is a bit hard right now, will see later */

			offset1 = bit_string.substring(0, 7);
			rs2 = bit_string.substring(7, 12);
			rs1 = bit_string.substring(12, 17);
			offset2 = bit_string.substring(20, 25);

			if (opcode.equals("sw")) {
				instruction_to_write += "\t" + opcode + " " + "x".concat(String.valueOf(Integer.parseInt(rs1, 2)))
						+ ", " + String.valueOf(getSignedValue(offset1 + offset2)) + "(" + "x"
						+ String.valueOf(getSignedValue(rs2)) + ")";
				instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
						instruction_to_write.matches(".*[a-zA-Z].*")
								? instruction_to_write
										.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
								: -1));

			} else {
				instruction_to_write += "\t" + opcode + " " + "x".concat(String.valueOf(Integer.parseInt(rs1, 2)))
						+ ", " + "x".concat(String.valueOf(getSignedValue(rs2))) + ", "
						+ "#".concat(String.valueOf(getSignedValue(offset1 + offset2)));
				instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
						instruction_to_write.matches(".*[a-zA-Z].*")
								? instruction_to_write
										.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
								: -1));

			}
			// control functions

			break;
		case 3: // addi, andi, ori, sll, sra
			offset = bit_string.substring(0, 12);
			rd = bit_string.substring(12, 17);
			rs = bit_string.substring(20, 25);
			immediate_value = getSignedValue(offset);
			if (opcode.equals("lw")) {
				instruction_to_write += "\t" + opcode + " " + "x".concat(String.valueOf(Integer.parseInt(rs, 2))) + ", "
						+ String.valueOf(getSignedValue(offset)) + "(" + "x" + String.valueOf(Integer.parseInt(rd, 2))
						+ ")";
				instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
						instruction_to_write.matches(".*[a-zA-Z].*")
								? instruction_to_write
										.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
								: -1));

			} else {
				instruction_to_write += "\t" + opcode + " " + "x".concat(String.valueOf(Integer.parseInt(rs, 2))) + ", "
						+ "x".concat(String.valueOf(Integer.parseInt(rd, 2))) + ", "
						+ "#".concat(String.valueOf(immediate_value));
				instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
						instruction_to_write.matches(".*[a-zA-Z].*")
								? instruction_to_write
										.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
								: -1));

			}
			// register functions
			/*
			 * register1 = rMap.get("x".concat(String.valueOf(Integer.parseInt(rs, 2))));
			 * register2 = rMap.get("x".concat(String.valueOf(Integer.parseInt(rd, 2))));
			 * 
			 * switch (opcode) { case "addi":
			 * 
			 * register2.value = register1.value + immediate_value; break; case "andi":
			 * register2.value = register1.value & immediate_value; break; case "ori":
			 * register2.value = register1.value | immediate_value; break; case "sll":
			 * register2.value = register1.value << immediate_value; break; case "sra":
			 * register2.value = register1.value >> immediate_value; break; }
			 */
			break;
		case 4:
			offset = bit_string.substring(0, 20);
			rd = bit_string.substring(20, 25);
			immediate_value = getSignedValue(offset);
			if (opcode.equals("break")) {
				instruction_to_write += "\t" + "break";
				instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
						instruction_to_write.matches(".*[a-zA-Z].*")
								? instruction_to_write
										.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
								: -1));
			}

			else {
				instruction_to_write += "\t" + opcode + " " + "x".concat(String.valueOf(Integer.parseInt(rd, 2))) + ", "
						+ "#".concat(String.valueOf(getSignedValue(offset)));
				instruction_to_simulate.setActualInstructionString(instruction_to_write.substring(
						instruction_to_write.matches(".*[a-zA-Z].*")
								? instruction_to_write
										.indexOf(instruction_to_write.replaceFirst("^[^a-zA-Z]+", "").charAt(0))
								: -1));

			}

//			register1 = rMap.get("x".concat(String.valueOf(Integer.parseInt(rd, 2))));
//			register1.value = current_address + immediate_value;
		default:
			break;
		}
		instruction_list.add(instruction_to_simulate);
		if (masterdebug)
			System.out.println(instruction_to_write);
		try {
			fw_disassembly.write(instruction_to_write + "\n");
		} catch (NumberFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	private int getCategory(String instruction_string) {
		String last2charsString = instruction_string.substring(instruction_string.length() - 2);
		switch (last2charsString) {
		case "00":
			return 1;
		case "01":
			return 2;
		case "10":
			return 3;
		case "11":
			return 4;
		}
		return 0;

	}

	private void writeOutToAssembly() {

		try {
			s1 = new Scanner(inputfile);
			data_value_found = false;
			while (s1.hasNext()) {
				nextLine = s1.nextLine();
				if (masterdebug)
					System.out.println((linenumber + 1) + ") The instruction is " + getOpcode(nextLine));
				if (!data_value_found) {
					processInstructionForDisassembly(nextLine, current_address);
					if (getOpcode(nextLine).equals("break")) {
						data_value_found = true;

					}
				} else {
					processDataValuesForDisassembly(nextLine, current_address);
				}

				linenumber++;
				current_address += 4;

			}
			s1.close();
			fw_disassembly.close();

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	public String getOpcode(String bitString) {

		String substring = bitString.substring(bitString.length() - 7, bitString.length() - 2);

		switch (getCategory(bitString)) {
		case 1:
			switch (substring) {
			case "00000":
				return "beq";
			case "00001":
				return "bne";
			case "00010":
				return "blt";
			case "00011":
				return "sw";
			case "00100":
				return "beq";

			}

			break;
		case 2:
			switch (substring) {
			case "00000":
				return "add";
			case "00001":
				return "sub";
			case "00010":
				return "and";
			case "00011":
				return "or";
			case "00100":
				return "beq";

			}

			break;
		case 3:
			switch (substring) {
			case "00000":
				return "addi";
			case "00001":
				return "andi";
			case "00010":
				return "ori";
			case "00011":
				return "sll";
			case "00100":
				return "srai";
			case "00101":
				return "lw";

			}
			break;
		case 4:
			switch (substring) {
			case "00000":
				return "jal";
			case "11111":
				return "break";

			}
			break;
		}

		return "Not found";
	}

	public void writeoutDisassembly() {
		initializeStuff();
		writeOutToAssembly();

	}

	private void printOutSimulatorCycle(int cycle, int instruction_address, String instruction) {
		try {
//			System.out.println("--------------------");
			fw_simulator.write("--------------------" + "\n");
//			System.out.println("Cycle " + cycle + ":\t" + instruction_address + "\t" + instruction);
			fw_simulator.write("Cycle " + cycle + ":\t" + instruction_address + "\t" + instruction + "\n");
//			System.out.println("Registers");
			fw_simulator.write("Registers" + "\n");
//			System.out.print("x00:\t");
			fw_simulator.write("x00:\t");
			for (int x = 0; x < 8; x++) {
//				System.out.print(rMap.get("x" + x).value);
				fw_simulator.write(String.valueOf(rMap.get("x" + x).value));
				if (((x + 1) % 8 != 0)) {
//					System.out.print("\t");
					fw_simulator.write("\t");
				}
			}
//			System.out.println("");
			fw_simulator.write("\n");
//			System.out.print("x08:\t");
			fw_simulator.write("x08:\t");
			for (int x = 8; x < 16; x++) {
//				System.out.print(rMap.get("x" + x).value);
				fw_simulator.write(String.valueOf(rMap.get("x" + x).value));
				if (((x + 1) % 8 != 0)) {
//					System.out.print("\t");
					fw_simulator.write("\t");
				}
			}
//			System.out.println("");
			fw_simulator.write("\n");
//			System.out.print("x16:\t");
			fw_simulator.write("x16:\t");
			for (int x = 16; x < 24; x++) {
//				System.out.print(rMap.get("x" + x).value);
				fw_simulator.write(String.valueOf(rMap.get("x" + x).value));
				if (((x + 1) % 8 != 0)) {
//					System.out.print("\t");
					fw_simulator.write("\t");
				}
			}
//			System.out.println("");
			fw_simulator.write("\n");
//			System.out.print("x24:\t");
			fw_simulator.write("x24:\t");
			for (int x = 24; x < 32; x++) {
//				System.out.print(rMap.get("x" + x).value);
				fw_simulator.write(String.valueOf(rMap.get("x" + x).value));
				if (((x + 1) % 8 != 0)) {
//					System.out.print("\t");
					fw_simulator.write("\t");
				}
			}
//			System.out.println("");
			fw_simulator.write("\n");
//			System.out.println("Data");
			fw_simulator.write("Data" + "\n");
			//////////////// memory printing
//			System.out.print(mList.get(0).address + ":\t");
			fw_simulator.write(mList.get(0).address + ":\t");
			for (int x = 0; x < mList.size(); x++) {
				if (x > 1 && (x % 8 == 0)) {
//					System.out.print("\n" + mList.get(x).getAddress());
					fw_simulator.write("\n" + mList.get(x).getAddress());
					if (x != (mList.size() - 1)) {
//						System.out.print(":\t");
						fw_simulator.write(":\t");
					}
				}
//				System.out.print(mList.get(x).getValue());
				fw_simulator.write(String.valueOf(mList.get(x).getValue()));
				if (x != (mList.size() - 1) && ((x + 1) % 8 != 0)) {
//					System.out.print("\t");
					fw_simulator.write("\t");
				}
			}
//			System.out.println("");
			fw_simulator.write("\n");
		} catch (IOException e) {

		}
	}

	public static void main(String[] args) {
		Vsim sim = new Vsim(args[0]);
		sim.writeoutDisassembly();
		sim.runSimulator();

	}

}
