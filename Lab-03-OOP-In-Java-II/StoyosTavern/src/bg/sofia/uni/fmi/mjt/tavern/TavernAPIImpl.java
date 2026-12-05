package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.Event;
import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
import bg.sofia.uni.fmi.mjt.tavern.event.Leave;

import bg.sofia.uni.fmi.mjt.tavern.exception.BannedGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.CheatingException;
import bg.sofia.uni.fmi.mjt.tavern.exception.GuestAlreadyInsideException;
import bg.sofia.uni.fmi.mjt.tavern.exception.InsultException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.ProvocationException;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;

import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;

public class TavernAPIImpl implements TavernAPI {
    private final int rakiaPrice;
    private Guest[] guests;
    private int guestCount;
    private String[] banned;
    private int bannedCount;

    public TavernAPIImpl(int rakiaPrice) {
        if (rakiaPrice <= 0) {
            throw new IllegalArgumentException();
        }

        this.rakiaPrice = rakiaPrice;
        guests = new Guest[10];
        banned = new String[10];
    }

    @Override
    public void admit(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException();
        }

        String name = guest.getName();

        if (isBanned(name)) {
            throw new BannedGuestException(name);
        }

        if (findGuest(name) != -1) {
            throw new GuestAlreadyInsideException(name);
        }

        guest.reset();

        if (guestCount == guests.length) {
            Guest[] newGuests = new Guest[guests.length * 2];
            System.arraycopy(guests, 0, newGuests, 0, guests.length);
            guests = newGuests;
        }

        guests[guestCount] = guest;
        guestCount++;
    }

    @Override
    public void handle(Event event) {
        if (event == null) {
            throw new IllegalArgumentException();
        }

        if (event instanceof Drink drink) {
            int index = requireGuest(drink.guest());
            guests[index].drink(drink.rakias(), rakiaPrice);
        } else if (event instanceof Pay pay) {
            int index = requireGuest(pay.guest());
            guests[index].pay(pay.amount());
        } else if (event instanceof Leave leave) {
            int index = requireGuest(leave.guest());
            Guest guest = guests[index];

            removeGuest(index);

            if (guest.getTab() > 0) {
                addBanned(guest.getName());
                throw new UnpaidTabException(guest.getName());
            }
        } else if (event instanceof Insult insult) {
            int fromIndex = requireGuest(insult.from());
            int toIndex = requireGuest(insult.to());

            handleProvocation(fromIndex, toIndex, false);
        } else if (event instanceof Cheat cheat) {
            int cheaterIndex = requireGuest(cheat.cheater());
            int victimIndex = requireGuest(cheat.victim());

            handleProvocation(cheaterIndex, victimIndex, true);
        }
    }

    private void handleProvocation(int instigatorIndex, int affectedIndex, boolean cheating) {
        Guest instigator = guests[instigatorIndex];
        Guest affected = guests[affectedIndex];

        Mood oldMood = affected.getMood();
        Mood newMood;

        if (cheating) {
            newMood = affected.reactToCheat(oldMood);
        } else {
            newMood = affected.reactToInsult(oldMood);
        }

        if (affected.isTipsy() && newMood != oldMood && isWorse(newMood, oldMood)) {
            newMood = newMood.escalate();
        }

        for (int i = 0; i < guestCount; i++) {
            if (i != instigatorIndex && i != affectedIndex) {
                newMood = guests[i].intervene(newMood);
            }
        }

        affected.setMood(newMood);

        if (newMood == Mood.BRAWLING) {
            String instigatorName = instigator.getName();
            String affectedName = affected.getName();

            int firstIndex = findGuest(instigatorName);
            if (firstIndex != -1) {
                removeGuest(firstIndex);
            }

            int secondIndex = findGuest(affectedName);
            if (secondIndex != -1) {
                removeGuest(secondIndex);
            }

            addBanned(instigatorName);
            addBanned(affectedName);

            ProvocationException cause;

            if (cheating) {
                cause = new CheatingException("Cheating");
            } else {
                cause = new InsultException("Insult");
            }

            throw new BrawlException("A brawl started", cause);
        }
    }

    private boolean isWorse(Mood newMood, Mood oldMood) {
        if (oldMood == Mood.CALM) {
            return newMood != Mood.CALM;
        }

        if (oldMood == Mood.TENSE) {
            return newMood == Mood.ANGRY || newMood == Mood.BRAWLING;
        }

        if (oldMood == Mood.ANGRY) {
            return newMood == Mood.BRAWLING;
        }

        return false;
    }

    @Override
    public Mood moodOf(String name) {
        return guests[requireGuest(name)].getMood();
    }

    @Override
    public int tabOf(String name) {
        return guests[requireGuest(name)].getTab();
    }

    @Override
    public String[] guestsInside() {
        String[] result = new String[guestCount];

        for (int i = 0; i < guestCount; i++) {
            result[i] = guests[i].getName();
        }

        return result;
    }

    @Override
    public String[] bannedGuests() {
        String[] result = new String[bannedCount];

        System.arraycopy(banned, 0, result, 0, bannedCount);

        return result;
    }

    private int requireGuest(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException();
        }

        int index = findGuest(name);

        if (index == -1) {
            throw new NoSuchGuestException(name);
        }

        return index;
    }

    private int findGuest(String name) {
        for (int i = 0; i < guestCount; i++) {
            if (guests[i].getName().equals(name)) {
                return i;
            }
        }

        return -1;
    }

    private boolean isBanned(String name) {
        for (int i = 0; i < bannedCount; i++) {
            if (banned[i].equals(name)) {
                return true;
            }
        }

        return false;
    }

    private void addBanned(String name) {
        if (isBanned(name)) {
            return;
        }

        if (bannedCount == banned.length) {
            String[] newBanned = new String[banned.length * 2];
            System.arraycopy(banned, 0, newBanned, 0, banned.length);
            banned = newBanned;
        }

        banned[bannedCount] = name;
        bannedCount++;
    }

    private void removeGuest(int index) {
        for (int i = index; i < guestCount - 1; i++) {
            guests[i] = guests[i + 1];
        }

        guestCount--;
        guests[guestCount] = null;
    }
}